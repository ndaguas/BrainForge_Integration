package com.uce.brainForge.backEnd.learning.application.query.usecase;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

final class LearningQuerySupport {

    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "correctanswer", "correct_answer", "answer", "respuesta", "respuestacorrecta",
            "respuesta_correcta", "iscorrect", "is_correct", "justification", "justificacion",
            "explanation", "explicacion", "feedback", "solution", "solucion"
    );

    private LearningQuerySupport() {
    }

    static List<Map<String, Object>> sanitizeQuestions(List<Map<String, Object>> questions) {
        if (questions == null || questions.isEmpty()) {
            return List.of();
        }
        List<Map<String, Object>> sanitized = new ArrayList<>(questions.size());
        for (Map<String, Object> q : questions) {
            sanitized.add(sanitizeMap(q));
        }
        return sanitized;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> sanitizeMap(Map<String, Object> source) {
        if (source == null) {
            return Map.of();
        }
        Map<String, Object> clean = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            String keyLower = entry.getKey() != null ? entry.getKey().toLowerCase(Locale.ROOT) : "";
            if (SENSITIVE_KEYS.contains(keyLower)) {
                continue;
            }
            Object val = entry.getValue();
            if (val instanceof Map<?, ?> nestedMap) {
                clean.put(entry.getKey(), sanitizeMap((Map<String, Object>) nestedMap));
            } else if (val instanceof List<?> nestedList) {
                List<Object> cleanedList = new ArrayList<>(nestedList.size());
                for (Object item : nestedList) {
                    cleanedList.add(item instanceof Map<?, ?> m ? sanitizeMap((Map<String, Object>) m) : item);
                }
                clean.put(entry.getKey(), cleanedList);
            } else {
                clean.put(entry.getKey(), val);
            }
        }
        return clean;
    }
}
