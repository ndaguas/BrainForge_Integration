package com.uce.brainForge.backEnd.aimodels.application.query.dto;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record AiModelView(
        UUID id,
        String name,
        String modelType,
        String version,
        String framework,
        String description,
        String artifactUri,
        String artifactHash,
        Map<String, Object> configuration,
        Map<String, Object> metrics,
        boolean active,
        UUID createdByUserId,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
