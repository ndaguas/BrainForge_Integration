package com.uce.brainForge.backEnd.learning.application.query.dto;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record PracticeView(
        UUID id,
        UUID moduleId,
        String title,
        String description,
        String practiceType,
        UUID aiModelId,
        String instructions,
        Map<String, Object> content,
        int orderIndex,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
