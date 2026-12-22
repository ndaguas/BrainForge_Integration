package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record EvaluationAttemptView(
        UUID id,
        UUID evaluationId,
        UUID studentId,
        int attemptNumber,
        Map<String, Object> answers,
        List<Map<String, Object>> questionSnapshot,
        BigDecimal score,
        int correctCount,
        int totalCount,
        DeliveryStatus deliveryStatus,
        Integer timeSpentSeconds,
        OffsetDateTime startedAt,
        OffsetDateTime deadlineAt,
        OffsetDateTime completedAt
) {
}
