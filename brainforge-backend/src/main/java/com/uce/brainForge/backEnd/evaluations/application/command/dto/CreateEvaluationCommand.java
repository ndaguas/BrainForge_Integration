package com.uce.brainForge.backEnd.evaluations.application.command.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CreateEvaluationCommand(
        UUID moduleId,
        String title,
        String instructions,
        List<Map<String, Object>> questions,
        BigDecimal passingScore,
        Boolean lockLabels,
        UUID createdByUserId,
        Integer maxAttempts,
        Integer durationMinutes,
        String code,
        String accessCode,
        Boolean requireAccessCode,
        String pinCode,
        OffsetDateTime closingDate
) {
}
