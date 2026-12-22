package com.uce.brainForge.backEnd.notifications.application.query.dto;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record NotificationView(
        UUID id,
        UUID userId,
        String title,
        String message,
        String type,
        boolean read,
        OffsetDateTime readAt,
        Map<String, Object> metadata,
        String sourceKey,
        OffsetDateTime createdAt
) {
}
