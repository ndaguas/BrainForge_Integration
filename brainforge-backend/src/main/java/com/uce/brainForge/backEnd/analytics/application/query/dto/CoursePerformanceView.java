package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CoursePerformanceView(
        UUID courseId,
        String courseCode,
        String courseTitle,
        String paralelo,
        String academicPeriodName,
        long enrolledStudents,
        BigDecimal averageProgressPct,
        BigDecimal averageActivityScore,
        BigDecimal averageEvaluationScore,
        BigDecimal evaluationPassRatePct
) {
}
