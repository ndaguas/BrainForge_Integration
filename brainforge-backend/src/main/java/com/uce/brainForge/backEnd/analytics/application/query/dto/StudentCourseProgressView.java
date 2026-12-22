package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record StudentCourseProgressView(
        UUID courseId,
        String courseCode,
        String courseTitle,
        String description,
        String paralelo,
        String academicPeriodName,
        String professorName,
        boolean accessEnabled,
        OffsetDateTime enrolledAt,
        long totalModules,
        long enabledModules,
        long totalActivities,
        long completedActivities,
        BigDecimal overallProgressPct,
        BigDecimal averageActivityScore,
        BigDecimal averageEvaluationScore
) {
}
