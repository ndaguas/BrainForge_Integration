package com.uce.brainForge.backEnd.notifications.application.command.dto;

import java.util.Map;
import java.util.UUID;

public record SendNotificationCommand(
        UUID userId,
        String title,
        String message,
        String type,
        Map<String, Object> metadata,
        String sourceKey
) {
}
