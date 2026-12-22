package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record StudentActivityItemView(
        UUID activityId,
        String activityTitle,
        UUID moduleId,
        String moduleTitle,
        UUID courseId,
        String courseTitle,
        Integer durationMinutes,
        OffsetDateTime closingDate,
        int maxAttempts,
        long attemptsUsed,
        String progressStatus,
        BigDecimal progressPct,
        BigDecimal bestScore
) {
}
