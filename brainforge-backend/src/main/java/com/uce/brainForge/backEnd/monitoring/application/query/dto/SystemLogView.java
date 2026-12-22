package com.uce.brainForge.backEnd.monitoring.application.query.dto;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record SystemLogView(
        UUID id,
        String level,
        String category,
        String action,
        UUID actorUserId,
        String resourceType,
        String resourceId,
        String message,
        Map<String, Object> details,
        String ipAddress,
        OffsetDateTime createdAt
) {
}
