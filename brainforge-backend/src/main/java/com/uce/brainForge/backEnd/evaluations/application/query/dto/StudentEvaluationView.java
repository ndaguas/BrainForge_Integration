package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record StudentEvaluationView(
        UUID id,
        UUID moduleId,
        String title,
        String instructions,
        List<Map<String, Object>> questions,
        BigDecimal passingScore,
        boolean lockLabels,
        boolean active,
        int maxAttempts,
        Integer durationMinutes,
        int revision,
        String code,
        boolean requireAccessCode,
        OffsetDateTime closingDate
) {
}
