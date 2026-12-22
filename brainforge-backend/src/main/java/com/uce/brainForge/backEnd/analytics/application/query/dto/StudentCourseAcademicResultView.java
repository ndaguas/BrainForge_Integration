package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record StudentCourseAcademicResultView(
        UUID courseId,
        String courseTitle,
        String itemType,
        UUID itemId,
        String itemTitle,
        UUID moduleId,
        String moduleTitle,
        long attemptsUsed,
        int maxAttempts,
        BigDecimal bestScore,
        BigDecimal latestScore,
        BigDecimal passingScore,
        Boolean passed,
        OffsetDateTime lastCompletedAt
) {
}
