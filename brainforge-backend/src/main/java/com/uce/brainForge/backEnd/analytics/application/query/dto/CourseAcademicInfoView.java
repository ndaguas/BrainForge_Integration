package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CourseAcademicInfoView(
        UUID courseId,
        String courseCode,
        String courseTitle,
        String paralelo,
        String academicPeriodName,
        String professorName,
        long enrolledStudents,
        long activeStudents,
        long totalModules,
        long totalActivities,
        long totalEvaluations,
        long completedActivityAttempts,
        long submittedEvaluationAttempts,
        BigDecimal averageActivityScore,
        BigDecimal averageEvaluationScore,
        BigDecimal averageProgressPct,
        BigDecimal evaluationPassRatePct
) {
}
