package com.uce.brainForge.backEnd.aimodels.application.command.dto;

import java.util.Map;
import java.util.UUID;

public record CreateAiModelCommand(
        String name,
        String modelType,
        String version,
        String framework,
        String description,
        String artifactUri,
        String artifactHash,
        Map<String, Object> configuration,
        Map<String, Object> metrics,
        UUID createdByUserId
) {
}
