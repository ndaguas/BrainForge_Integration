package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record UniversityCourseAcademicResultView(
        UUID courseId,
        String courseCode,
        String courseTitle,
        String paralelo,
        UUID institutionId,
        String institutionName,
        UUID academicPeriodId,
        String academicPeriodName,
        UUID professorId,
        String professorName,
        boolean active,
        long enrolledStudents,
        long totalModules,
        long totalActivities,
        long totalEvaluations,
        BigDecimal averageActivityScore,
        BigDecimal averageEvaluationScore,
        BigDecimal passRatePct
) {
}
