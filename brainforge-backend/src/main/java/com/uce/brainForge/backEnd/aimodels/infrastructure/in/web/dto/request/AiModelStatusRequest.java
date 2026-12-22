package com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotNull;

public record AiModelStatusRequest(
        @NotNull(message = "active is required")
        Boolean active
) {
}
