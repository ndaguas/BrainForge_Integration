package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotNull;

import java.util.Map;

public record UserPreferenceRequest(
        @NotNull(message = "preferences is required")
        Map<String, Object> preferences
) {
}
