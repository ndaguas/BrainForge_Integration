package com.uce.brainForge.backEnd.learning.application.query.dto;

import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record ActivityAttemptView(
        UUID id,
        UUID activityId,
        UUID studentId,
        int attemptNumber,
        Map<String, Object> progressData,
        DeliveryStatus deliveryStatus,
        int maxAttempts,
        BigDecimal score,
        int correctCount,
        int totalCount,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt,
        OffsetDateTime updatedAt
) {
}
