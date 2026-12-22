package com.uce.brainForge.backEnd.learning.application.query.dto;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ActivityView(
        UUID id,
        UUID moduleId,
        String title,
        String instructions,
        List<Map<String, Object>> questions,
        int orderIndex,
        Integer durationMinutes,
        OffsetDateTime closingDate,
        int maxAttempts,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
