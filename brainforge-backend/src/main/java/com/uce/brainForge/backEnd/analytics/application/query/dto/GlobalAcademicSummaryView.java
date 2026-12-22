package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;

public record GlobalAcademicSummaryView(
        long totalUniversities,
        long activeUniversities,
        long totalUsers,
        long totalStudents,
        long totalProfessors,
        long totalCourses,
        long activeCourses,
        long totalActivities,
        long totalEvaluations,
        long totalActivityAttempts,
        long totalEvaluationAttempts,
        BigDecimal averageActivityScore,
        BigDecimal averageEvaluationScore,
        BigDecimal evaluationPassRatePct
) {
}
