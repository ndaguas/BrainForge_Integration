package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotNull;

public record StudentAccessToggleRequest(
        @NotNull(message = "accessEnabled is required")
        Boolean accessEnabled
) {
}
