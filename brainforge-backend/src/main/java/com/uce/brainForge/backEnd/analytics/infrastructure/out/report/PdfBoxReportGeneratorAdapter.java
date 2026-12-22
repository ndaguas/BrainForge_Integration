package com.uce.brainForge.backEnd.analytics.infrastructure.out.report;

import com.uce.brainForge.backEnd.analytics.application.query.port.out.PdfReportGeneratorPort;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.text.Normalizer;
import java.util.List;
import java.util.Map;

@Component
public class PdfBoxReportGeneratorAdapter implements PdfReportGeneratorPort {

    private static final float MARGIN = 40f;
    private static final float LINE_HEIGHT = 15f;

    @Override
    public byte[] generateTableReport(String title,
                                      String subtitle,
                                      Map<String, String> metadata,
                                      List<String> headers,
                                      List<List<String>> rows) {
        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            PDType1Font boldFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font regularFont = new PDType1Font(Standard14Fonts.FontName.HELVETICA);

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDPageContentStream cs = new PDPageContentStream(document, page);

            float pageWidth = page.getMediaBox().getWidth();
            float usableWidth = pageWidth - (2 * MARGIN);
            float y = page.getMediaBox().getHeight() - MARGIN;

            // Title & Subtitle
            writeText(cs, boldFont, 15, MARGIN, y, sanitize(title));
            y -= 20;
            if (subtitle != null && !subtitle.isBlank()) {
                writeText(cs, regularFont, 10, MARGIN, y, sanitize(subtitle));
                y -= 18;
            }

            // Metadata key-value block
            if (metadata != null && !metadata.isEmpty()) {
                for (Map.Entry<String, String> entry : metadata.entrySet()) {
                    if (y < MARGIN + 40) {
                        cs.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        cs = new PDPageContentStream(document, page);
                        y = page.getMediaBox().getHeight() - MARGIN;
                    }
                    String line = sanitize(entry.getKey()) + ": " + sanitize(entry.getValue());
                    writeText(cs, regularFont, 9, MARGIN, y, truncate(line, 95));
                    y -= LINE_HEIGHT;
                }
                y -= 8;
            }

            // Table headers
            int colCount = Math.max(1, headers.size());
            float colWidth = usableWidth / colCount;
            int maxCharsPerCol = Math.max(8, (int) (colWidth / 5.2f));

            drawTableRow(cs, boldFont, 8.5f, MARGIN, y, colWidth, maxCharsPerCol, headers);
            y -= 6;
            cs.moveTo(MARGIN, y);
            cs.lineTo(pageWidth - MARGIN, y);
            cs.stroke();
            y -= LINE_HEIGHT;

            // Table body rows
            if (rows != null) {
                for (List<String> row : rows) {
                    if (y < MARGIN + 20) {
                        cs.close();
                        page = new PDPage(PDRectangle.A4);
                        document.addPage(page);
                        cs = new PDPageContentStream(document, page);
                        y = page.getMediaBox().getHeight() - MARGIN;
                        drawTableRow(cs, boldFont, 8.5f, MARGIN, y, colWidth, maxCharsPerCol, headers);
                        y -= 6;
                        cs.moveTo(MARGIN, y);
                        cs.lineTo(pageWidth - MARGIN, y);
                        cs.stroke();
                        y -= LINE_HEIGHT;
                    }
                    drawTableRow(cs, regularFont, 8f, MARGIN, y, colWidth, maxCharsPerCol, row);
                    y -= LINE_HEIGHT;
                }
            }

            cs.close();
            document.save(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate PDF report", ex);
        }
    }

    private void drawTableRow(PDPageContentStream cs,
                              PDType1Font font,
                              float fontSize,
                              float startX,
                              float y,
                              float colWidth,
                              int maxChars,
                              List<String> values) throws IOException {
        for (int i = 0; i < values.size(); i++) {
            float x = startX + (i * colWidth);
            String cellText = truncate(sanitize(values.get(i)), maxChars);
            writeText(cs, font, fontSize, x, y, cellText);
        }
    }

    private void writeText(PDPageContentStream cs,
                           PDType1Font font,
                           float fontSize,
                           float x,
                           float y,
                           String text) throws IOException {
        cs.beginText();
        cs.setFont(font, fontSize);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
    }

    private String sanitize(String input) {
        if (input == null) {
            return "";
        }
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        StringBuilder sb = new StringBuilder(normalized.length());
        for (int i = 0; i < normalized.length(); i++) {
            char c = normalized.charAt(i);
            if (c >= 32 && c <= 126) {
                sb.append(c);
            } else if (c == '\n' || c == '\r' || c == '\t') {
                sb.append(' ');
            }
        }
        return sb.toString();
    }

    private String truncate(String text, int maxLen) {
        if (text.length() <= maxLen) {
            return text;
        }
        return maxLen > 3 ? text.substring(0, maxLen - 3) + "..." : text.substring(0, maxLen);
    }
}
