package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record ActivityNoteReportRowView(
        UUID attemptId,
        UUID activityId,
        String activityTitle,
        String courseTitle,
        UUID studentId,
        String studentName,
        String studentEmail,
        int attemptNumber,
        String deliveryStatus,
        BigDecimal score,
        int correctCount,
        int totalCount,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt
) {
}
