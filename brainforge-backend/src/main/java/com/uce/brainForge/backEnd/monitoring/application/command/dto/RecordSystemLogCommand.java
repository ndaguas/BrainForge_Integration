package com.uce.brainForge.backEnd.monitoring.application.command.dto;

import java.util.Map;
import java.util.UUID;

public record RecordSystemLogCommand(
        String level,
        String category,
        String action,
        UUID actorUserId,
        String resourceType,
        String resourceId,
        String message,
        Map<String, Object> details,
        String ipAddress
) {
}
