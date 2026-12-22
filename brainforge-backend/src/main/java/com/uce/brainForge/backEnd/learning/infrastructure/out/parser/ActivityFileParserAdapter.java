package com.uce.brainForge.backEnd.learning.infrastructure.out.parser;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.learning.application.command.port.out.ActivityFileParserPort;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Component
public class ActivityFileParserAdapter implements ActivityFileParserPort {

    private final ObjectMapper objectMapper;

    public ActivityFileParserAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public List<Map<String, Object>> parseQuestions(InputStream content, String filename) {
        if (content == null) {
            throw new BusinessRuleException("EMPTY_FILE", "Uploaded file content must not be null");
        }
        String lower = filename != null ? filename.trim().toLowerCase(Locale.ROOT) : "";
        if (lower.endsWith(".json")) {
            return parseJson(content);
        }
        if (lower.endsWith(".csv")) {
            return parseCsv(content);
        }
        throw new BusinessRuleException("UNSUPPORTED_FILE_TYPE", "Only .csv and .json files are supported");
    }

    private List<Map<String, Object>> parseJson(InputStream content) {
        try {
            List<Map<String, Object>> parsed = objectMapper.readValue(content, new TypeReference<>() {});
            if (parsed == null || parsed.isEmpty()) {
                throw new BusinessRuleException("EMPTY_QUESTIONS_FILE", "JSON file does not contain any questions");
            }
            List<Map<String, Object>> normalized = new ArrayList<>(parsed.size());
            for (int i = 0; i < parsed.size(); i++) {
                Map<String, Object> q = new LinkedHashMap<>(parsed.get(i));
                q.putIfAbsent("questionKey", "q_" + (i + 1));
                normalized.add(q);
            }
            return normalized;
        } catch (BusinessRuleException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new BusinessRuleException("INVALID_JSON_FILE", "Failed to parse activity questions JSON: " + ex.getMessage());
        }
    }

    private List<Map<String, Object>> parseCsv(InputStream content) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(content, StandardCharsets.UTF_8))) {
            String headerLine = reader.readLine();
            if (headerLine == null || headerLine.isBlank()) {
                throw new BusinessRuleException("EMPTY_QUESTIONS_FILE", "CSV file is empty");
            }
            List<String> headers = splitCsvLine(headerLine).stream()
                    .map(h -> h.trim().toLowerCase(Locale.ROOT))
                    .toList();
            int promptIdx = indexOfAny(headers, "prompt", "question", "pregunta");
            int optionsIdx = indexOfAny(headers, "options", "opciones");
            int answerIdx = indexOfAny(headers, "correctanswer", "correct_answer", "answer", "respuesta");
            int pointsIdx = indexOfAny(headers, "points", "puntos");
            int justIdx = indexOfAny(headers, "justification", "justificacion", "explanation");
            if (promptIdx < 0) {
                throw new BusinessRuleException("INVALID_CSV_HEADER", "CSV must contain a 'prompt' or 'question' column");
            }

            List<Map<String, Object>> result = new ArrayList<>();
            String line;
            int rowNum = 0;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                rowNum++;
                List<String> cols = splitCsvLine(line);
                String prompt = getCol(cols, promptIdx);
                if (prompt.isBlank()) {
                    continue;
                }
                String correctAnswer = answerIdx >= 0 ? getCol(cols, answerIdx) : "";
                BigDecimal points = parsePoints(pointsIdx >= 0 ? getCol(cols, pointsIdx) : null);

                Map<String, Object> q = new LinkedHashMap<>();
                q.put("questionKey", "q_" + rowNum);
                q.put("prompt", prompt);
                q.put("points", points);
                if (!correctAnswer.isBlank()) {
                    q.put("correctAnswer", correctAnswer);
                }
                if (optionsIdx >= 0) {
                    String rawOpts = getCol(cols, optionsIdx);
                    if (!rawOpts.isBlank()) {
                        String[] tokens = rawOpts.split("[;|]");
                        List<Map<String, Object>> optMaps = new ArrayList<>();
                        for (int j = 0; j < tokens.length; j++) {
                            String text = tokens[j].trim();
                            if (text.isEmpty()) {
                                continue;
                            }
                            String key = String.valueOf((char) ('A' + j));
                            boolean isCorrect = !correctAnswer.isBlank()
                                    && (text.equalsIgnoreCase(correctAnswer) || key.equalsIgnoreCase(correctAnswer));
                            Map<String, Object> om = new LinkedHashMap<>();
                            om.put("optionKey", key);
                            om.put("optionText", text);
                            om.put("isCorrect", isCorrect);
                            om.put("orderIndex", j);
                            optMaps.add(om);
                        }
                        q.put("options", optMaps);
                    }
                }
                if (justIdx >= 0) {
                    String justification = getCol(cols, justIdx);
                    if (!justification.isBlank()) {
                        q.put("justification", justification);
                    }
                }
                result.add(q);
            }
            if (result.isEmpty()) {
                throw new BusinessRuleException("EMPTY_QUESTIONS_FILE", "CSV file does not contain any valid questions");
            }
            return result;
        } catch (IOException ex) {
            throw new BusinessRuleException("FILE_READ_ERROR", "Unable to read CSV file");
        }
    }

    private int indexOfAny(List<String> headers, String... names) {
        for (String name : names) {
            int idx = headers.indexOf(name);
            if (idx >= 0) {
                return idx;
            }
        }
        return -1;
    }

    private String getCol(List<String> cols, int idx) {
        return (idx >= 0 && idx < cols.size()) ? cols.get(idx).trim() : "";
    }

    private BigDecimal parsePoints(String raw) {
        if (raw == null || raw.isBlank()) {
            return BigDecimal.ONE;
        }
        try {
            BigDecimal val = new BigDecimal(raw.trim());
            return val.compareTo(BigDecimal.ZERO) > 0 ? val : BigDecimal.ONE;
        } catch (NumberFormatException ex) {
            return BigDecimal.ONE;
        }
    }

    private List<String> splitCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                tokens.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        tokens.add(current.toString());
        return tokens;
    }
}
