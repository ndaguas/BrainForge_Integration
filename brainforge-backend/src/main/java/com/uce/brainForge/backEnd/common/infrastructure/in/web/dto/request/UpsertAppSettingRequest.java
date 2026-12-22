package com.uce.brainForge.backEnd.common.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpsertAppSettingRequest(
        @NotNull(message = "value is required")
        Object value,

        @Size(max = 30, message = "valueType must not exceed 30 characters")
        String valueType
) {
}
