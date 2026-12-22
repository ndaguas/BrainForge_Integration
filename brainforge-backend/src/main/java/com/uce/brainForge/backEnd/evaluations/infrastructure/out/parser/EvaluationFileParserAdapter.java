package com.uce.brainForge.backEnd.evaluations.infrastructure.out.parser;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.ParsedEvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.ParsedQuestionOption;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationFileParserPort;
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
public class EvaluationFileParserAdapter implements EvaluationFileParserPort {

    private final ObjectMapper objectMapper;

    public EvaluationFileParserAdapter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public List<ParsedEvaluationQuestion> parse(InputStream inputStream, String filename) {
        if (inputStream == null || filename == null || filename.isBlank()) {
            throw new BusinessRuleException("INVALID_FILE", "File and filename are required");
        }
        String lower = filename.trim().toLowerCase(Locale.ROOT);
        if (lower.endsWith(".json")) {
            return parseJson(inputStream);
        }
        if (lower.endsWith(".csv")) {
            return parseCsv(inputStream);
        }
        throw new BusinessRuleException("UNSUPPORTED_FILE_TYPE", "Only .csv and .json question files are supported");
    }

    private List<ParsedEvaluationQuestion> parseJson(InputStream inputStream) {
        try {
            List<Map<String, Object>> rawList = objectMapper.readValue(
                    inputStream, new TypeReference<List<Map<String, Object>>>() {});
            List<ParsedEvaluationQuestion> result = new ArrayList<>(rawList.size());
            for (int i = 0; i < rawList.size(); i++) {
                result.add(mapRawJsonQuestion(rawList.get(i), i));
            }
            return result;
        } catch (Exception ex) {
            throw new BusinessRuleException("INVALID_JSON_FILE", "Failed to parse questions JSON: " + ex.getMessage());
        }
    }

    private ParsedEvaluationQuestion mapRawJsonQuestion(Map<String, Object> raw, int index) {
        String key = raw.get("questionKey") != null ? raw.get("questionKey").toString().trim() : "q_" + (index + 1);
        Object promptObj = raw.get("prompt") != null ? raw.get("prompt") : raw.get("question");
        if (promptObj == null || promptObj.toString().isBlank()) {
            throw new BusinessRuleException("INVALID_QUESTION_ROW", "Question #" + (index + 1) + " is missing 'prompt'");
        }
        BigDecimal points = parsePoints(raw.get("points"), BigDecimal.ONE);
        List<ParsedQuestionOption> options = parseOptions(raw.get("options"), raw.get("correctAnswer"));
        Map<String, Object> metadata = new LinkedHashMap<>();
        if (raw.get("justification") != null) {
            metadata.put("justification", raw.get("justification").toString());
        }
        return new ParsedEvaluationQuestion(key, promptObj.toString().trim(), points, options, metadata);
    }

    private List<ParsedEvaluationQuestion> parseCsv(InputStream inputStream) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String header = reader.readLine();
            if (header == null) {
                return List.of();
            }
            List<ParsedEvaluationQuestion> result = new ArrayList<>();
            String line;
            int idx = 0;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                idx++;
                List<String> cols = splitCsvLine(line);
                if (cols.size() < 3) {
                    throw new BusinessRuleException("INVALID_CSV_ROW", "CSV row " + idx + " must have at least 3 columns");
                }
                String prompt = cols.get(0).trim();
                String optionsCell = cols.get(1).trim();
                String correctAnswer = cols.get(2).trim();
                BigDecimal points = cols.size() > 3 && !cols.get(3).isBlank()
                        ? parsePoints(cols.get(3), BigDecimal.ONE)
                        : BigDecimal.ONE;
                Map<String, Object> metadata = new LinkedHashMap<>();
                if (cols.size() > 4 && !cols.get(4).isBlank()) {
                    metadata.put("justification", cols.get(4).trim());
                }
                List<ParsedQuestionOption> options = parseSemicolonOptions(optionsCell, correctAnswer);
                result.add(new ParsedEvaluationQuestion("q_" + idx, prompt, points, options, metadata));
            }
            return result;
        } catch (IOException ex) {
            throw new BusinessRuleException("INVALID_CSV_FILE", "Failed to read CSV file: " + ex.getMessage());
        }
    }

    private List<ParsedQuestionOption> parseOptions(Object optionsObj, Object correctAnswerObj) {
        String expected = correctAnswerObj != null ? correctAnswerObj.toString().trim() : null;
        if (optionsObj instanceof String str) {
            return parseSemicolonOptions(str, expected);
        }
        if (optionsObj instanceof List<?> list) {
            List<ParsedQuestionOption> parsed = new ArrayList<>(list.size());
            for (int i = 0; i < list.size(); i++) {
                Object item = list.get(i);
                if (item instanceof Map<?, ?> map) {
                    String optKey = map.get("optionKey") != null ? map.get("optionKey").toString().trim() : "opt_" + (i + 1);
                    String optText = map.get("optionText") != null ? map.get("optionText").toString().trim() : optKey;
                    boolean isCorrect = Boolean.TRUE.equals(map.get("isCorrect"))
                            || (expected != null && (optKey.equalsIgnoreCase(expected) || optText.equalsIgnoreCase(expected)));
                    parsed.add(new ParsedQuestionOption(optKey, optText, isCorrect));
                } else if (item != null) {
                    String text = item.toString().trim();
                    String optKey = String.valueOf((char) ('A' + i));
                    boolean isCorrect = expected != null && (text.equalsIgnoreCase(expected) || optKey.equalsIgnoreCase(expected));
                    parsed.add(new ParsedQuestionOption(optKey, text, isCorrect));
                }
            }
            return parsed;
        }
        return List.of();
    }

    private List<ParsedQuestionOption> parseSemicolonOptions(String cell, String expected) {
        if (cell == null || cell.isBlank()) {
            return List.of();
        }
        String[] parts = cell.split(";");
        List<ParsedQuestionOption> parsed = new ArrayList<>(parts.length);
        for (int i = 0; i < parts.length; i++) {
            String text = parts[i].trim();
            if (text.isEmpty()) {
                continue;
            }
            String key = String.valueOf((char) ('A' + parsed.size()));
            boolean isCorrect = expected != null && (text.equalsIgnoreCase(expected) || key.equalsIgnoreCase(expected));
            parsed.add(new ParsedQuestionOption(key, text, isCorrect));
        }
        return parsed;
    }

    private BigDecimal parsePoints(Object raw, BigDecimal defaultVal) {
        if (raw == null) {
            return defaultVal;
        }
        try {
            BigDecimal val = new BigDecimal(raw.toString().trim());
            if (val.compareTo(BigDecimal.ZERO) <= 0) {
                throw new BusinessRuleException("INVALID_QUESTION_POINTS", "Question points must be > 0");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new BusinessRuleException("INVALID_QUESTION_POINTS", "Invalid numeric points value: " + raw);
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
