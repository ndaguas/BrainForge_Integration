package com.uce.brainForge.backEnd.monitoring.application.command.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record ApplicationRefreshResult(
        String status,
        List<String> clearedCaches,
        boolean databaseHealthy,
        OffsetDateTime refreshedAt
) {
}
