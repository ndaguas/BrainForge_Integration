package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public record EvaluationAttemptResponse(
        UUID id,
        UUID evaluationId,
        UUID studentId,
        int attemptNumber,
        Map<String, Object> answers,
        List<Map<String, Object>> questionSnapshot,
        BigDecimal score,
        int correctCount,
        int totalCount,
        String deliveryStatus,
        Integer timeSpentSeconds,
        OffsetDateTime startedAt,
        OffsetDateTime deadlineAt,
        OffsetDateTime completedAt
) {
    private static final Set<String> SENSITIVE_KEYS = Set.of(
            "correctanswer", "correct_answer", "iscorrect", "is_correct",
            "justification", "justificacion", "explanation", "explicacion", "feedback", "solution", "solucion"
    );

    public static EvaluationAttemptResponse fromDomain(EvaluationAttempt d) {
        return new EvaluationAttemptResponse(
                d.getId(), d.getEvaluationId(), d.getStudentId(), d.getAttemptNumber(),
                d.getAnswers(), d.getQuestionSnapshot(), d.getScore(), d.getCorrectCount(),
                d.getTotalCount(), d.getDeliveryStatus().toDbValue(), d.getTimeSpentSeconds(),
                d.getStartedAt(), d.getDeadlineAt(), d.getCompletedAt()
        );
    }

    public static EvaluationAttemptResponse sanitizedFromDomain(EvaluationAttempt d) {
        return new EvaluationAttemptResponse(
                d.getId(), d.getEvaluationId(), d.getStudentId(), d.getAttemptNumber(),
                d.getAnswers(), sanitizeList(d.getQuestionSnapshot()), d.getScore(), d.getCorrectCount(),
                d.getTotalCount(), d.getDeliveryStatus().toDbValue(), d.getTimeSpentSeconds(),
                d.getStartedAt(), d.getDeadlineAt(), d.getCompletedAt()
        );
    }

    public static EvaluationAttemptResponse fromView(EvaluationAttemptView v, boolean sanitizeSnapshot) {
        return new EvaluationAttemptResponse(
                v.id(), v.evaluationId(), v.studentId(), v.attemptNumber(),
                v.answers(),
                sanitizeSnapshot ? sanitizeList(v.questionSnapshot()) : v.questionSnapshot(),
                v.score(), v.correctCount(), v.totalCount(),
                v.deliveryStatus().toDbValue(), v.timeSpentSeconds(),
                v.startedAt(), v.deadlineAt(), v.completedAt()
        );
    }

    private static List<Map<String, Object>> sanitizeList(List<Map<String, Object>> source) {
        if (source == null || source.isEmpty()) {
            return List.of();
        }
        List<Map<String, Object>> cleaned = new ArrayList<>(source.size());
        for (Map<String, Object> item : source) {
            cleaned.add(sanitizeMap(item));
        }
        return cleaned;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> sanitizeMap(Map<String, Object> source) {
        if (source == null) {
            return Map.of();
        }
        Map<String, Object> out = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : source.entrySet()) {
            String keyLower = entry.getKey() != null ? entry.getKey().toLowerCase(Locale.ROOT) : "";
            if (SENSITIVE_KEYS.contains(keyLower)) {
                continue;
            }
            Object val = entry.getValue();
            if (val instanceof Map<?, ?> nested) {
                out.put(entry.getKey(), sanitizeMap((Map<String, Object>) nested));
            } else if (val instanceof List<?> nestedList) {
                List<Object> listOut = new ArrayList<>(nestedList.size());
                for (Object elem : nestedList) {
                    listOut.add(elem instanceof Map<?, ?> m ? sanitizeMap((Map<String, Object>) m) : elem);
                }
                out.put(entry.getKey(), listOut);
            } else {
                out.put(entry.getKey(), val);
            }
        }
        return out;
    }
}
