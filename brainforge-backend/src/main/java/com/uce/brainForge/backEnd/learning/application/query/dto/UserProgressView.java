package com.uce.brainForge.backEnd.learning.application.query.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UserProgressView(
        UUID id,
        UUID studentId,
        UUID activityId,
        String status,
        BigDecimal progressPct,
        OffsetDateTime lastAccessedAt,
        OffsetDateTime completedAt,
        OffsetDateTime updatedAt
) {
}
