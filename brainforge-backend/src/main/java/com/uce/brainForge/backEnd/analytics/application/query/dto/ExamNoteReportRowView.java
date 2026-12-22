package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ExamNoteReportRowView(
        UUID attemptId,
        UUID evaluationId,
        String evaluationTitle,
        String courseTitle,
        UUID studentId,
        String studentName,
        String studentEmail,
        int attemptNumber,
        String deliveryStatus,
        BigDecimal score,
        BigDecimal passingScore,
        boolean passed,
        int correctCount,
        int totalCount,
        Integer timeSpentSeconds,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt
) {
}
