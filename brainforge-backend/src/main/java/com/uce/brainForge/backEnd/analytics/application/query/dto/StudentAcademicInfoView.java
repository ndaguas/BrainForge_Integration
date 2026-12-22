package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record StudentAcademicInfoView(
        UUID courseId,
        String courseTitle,
        UUID studentId,
        String fullName,
        String email,
        String enrollmentNumber,
        boolean accessEnabled,
        OffsetDateTime enrolledAt,
        long completedActivities,
        long totalActivities,
        BigDecimal averageProgressPct,
        BigDecimal averageActivityScore,
        long completedEvaluations,
        long totalEvaluations,
        BigDecimal averageEvaluationScore,
        long passedEvaluations
) {
}
