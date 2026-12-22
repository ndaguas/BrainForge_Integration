package com.uce.brainForge.backEnd.identity.application.query.dto;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record UserPreferenceView(
        UUID userId,
        Map<String, Object> preferences,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
