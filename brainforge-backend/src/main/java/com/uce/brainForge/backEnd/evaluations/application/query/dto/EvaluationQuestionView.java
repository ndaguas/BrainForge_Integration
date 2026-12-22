package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record EvaluationQuestionView(
        UUID id,
        UUID evaluationId,
        int revision,
        String questionKey,
        String prompt,
        BigDecimal points,
        int orderIndex,
        Map<String, Object> metadata,
        List<EvaluationQuestionOptionView> options,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
