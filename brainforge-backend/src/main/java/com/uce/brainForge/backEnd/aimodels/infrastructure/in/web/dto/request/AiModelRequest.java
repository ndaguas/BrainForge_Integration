package com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Map;

public record AiModelRequest(
        @NotBlank(message = "name is required")
        @Size(max = 150)
        String name,

        @NotBlank(message = "modelType is required (vision, classification, detection, tutor)")
        @Size(max = 50)
        String modelType,

        @NotBlank(message = "version is required")
        @Size(max = 50)
        String version,

        @Size(max = 80)
        String framework,

        String description,
        String artifactUri,

        @Size(max = 128)
        String artifactHash,

        Map<String, Object> configuration,
        Map<String, Object> metrics
) {
}
