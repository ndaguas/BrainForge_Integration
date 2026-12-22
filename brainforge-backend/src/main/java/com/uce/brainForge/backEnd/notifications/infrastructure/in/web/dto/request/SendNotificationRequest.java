package com.uce.brainForge.backEnd.notifications.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;
import java.util.UUID;

public record SendNotificationRequest(
        @NotNull(message = "userId is required")
        UUID userId,

        @NotBlank(message = "title is required")
        @Size(max = 200)
        String title,

        @NotBlank(message = "message is required")
        String message,

        @Size(max = 50)
        String type,

        Map<String, Object> metadata,
        String sourceKey
) {
}
