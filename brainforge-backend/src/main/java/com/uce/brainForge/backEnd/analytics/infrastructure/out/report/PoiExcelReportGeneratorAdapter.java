package com.uce.brainForge.backEnd.analytics.infrastructure.out.report;

import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Component
public class PoiExcelReportGeneratorAdapter implements ExcelReportGeneratorPort {

    @Override
    public byte[] generateWorkbook(String sheetName, List<String> headers, List<List<Object>> rows) {
        String safeSheetName = (sheetName == null || sheetName.isBlank())
                ? "Reporte"
                : sheetName.replaceAll("[\\\\/?*\\[\\]:]", "_");
        if (safeSheetName.length() > 31) {
            safeSheetName = safeSheetName.substring(0, 31);
        }

        try (XSSFWorkbook workbook = new XSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(safeSheetName);

            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);

            CellStyle bodyStyle = workbook.createCellStyle();
            bodyStyle.setBorderBottom(BorderStyle.HAIR);

            int[] maxWidths = new int[headers.size()];
            Row headerRow = sheet.createRow(0);
            for (int col = 0; col < headers.size(); col++) {
                String text = headers.get(col) != null ? headers.get(col) : "";
                Cell cell = headerRow.createCell(col);
                cell.setCellValue(text);
                cell.setCellStyle(headerStyle);
                maxWidths[col] = Math.max(10, text.length() + 4);
            }

            if (rows != null) {
                for (int r = 0; r < rows.size(); r++) {
                    Row row = sheet.createRow(r + 1);
                    List<Object> values = rows.get(r);
                    for (int col = 0; col < headers.size(); col++) {
                        Object val = (values != null && col < values.size()) ? values.get(col) : "";
                        Cell cell = row.createCell(col);
                        cell.setCellStyle(bodyStyle);
                        int len = writeCellValue(cell, val);
                        if (len + 3 > maxWidths[col]) {
                            maxWidths[col] = Math.min(50, len + 3);
                        }
                    }
                }
            }

            for (int col = 0; col < headers.size(); col++) {
                sheet.setColumnWidth(col, maxWidths[col] * 256);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to generate Excel workbook", ex);
        }
    }

    private int writeCellValue(Cell cell, Object val) {
        if (val == null) {
            cell.setCellValue("");
            return 0;
        }
        if (val instanceof BigDecimal bd) {
            cell.setCellValue(bd.doubleValue());
            return bd.toPlainString().length();
        }
        if (val instanceof Number num) {
            cell.setCellValue(num.doubleValue());
            return num.toString().length();
        }
        if (val instanceof Boolean b) {
            cell.setCellValue(b);
            return 5;
        }
        String text = val.toString();
        cell.setCellValue(text);
        return text.length();
    }
}
