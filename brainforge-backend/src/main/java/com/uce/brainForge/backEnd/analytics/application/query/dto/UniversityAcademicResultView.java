package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record UniversityAcademicResultView(
        UUID institutionId,
        String institutionName,
        String institutionCode,
        String campus,
        String city,
        boolean active,
        long totalDepartments,
        long totalCourses,
        long totalProfessors,
        long totalStudents,
        long totalActivityAttempts,
        long totalEvaluationAttempts,
        BigDecimal averageActivityScore,
        BigDecimal averageEvaluationScore,
        BigDecimal passRatePct
) {
}
