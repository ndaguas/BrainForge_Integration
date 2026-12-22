package com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "active is required")
        Boolean active
) {
}
