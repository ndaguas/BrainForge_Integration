package com.uce.brainForge.backEnd.monitoring.application.query.dto;

import java.time.OffsetDateTime;
import java.util.List;

public record ApplicationStatusView(
        String status,
        String applicationName,
        String javaVersion,
        boolean databaseHealthy,
        long uptimeSeconds,
        long usedMemoryMb,
        long maxMemoryMb,
        int activeThreads,
        int availableProcessors,
        List<String> activeCaches,
        OffsetDateTime checkedAt
) {
}
