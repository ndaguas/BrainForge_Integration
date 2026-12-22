package com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record AiModelMetricsRequest(
        @NotNull(message = "metrics is required")
        Map<String, Object> metrics
) {
}
