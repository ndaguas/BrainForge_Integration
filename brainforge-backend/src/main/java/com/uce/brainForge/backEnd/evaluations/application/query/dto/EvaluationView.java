package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record EvaluationView(
        UUID id,
        UUID moduleId,
        String title,
        String instructions,
        List<Map<String, Object>> questions,
        BigDecimal passingScore,
        boolean lockLabels,
        UUID createdByUserId,
        boolean active,
        int maxAttempts,
        Integer durationMinutes,
        int revision,
        String code,
        String accessCode,
        boolean requireAccessCode,
        String pinCode,
        OffsetDateTime closingDate,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
