package com.uce.brainForge.backEnd.learning.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PracticeAccessView(
        UUID id,
        UUID practiceId,
        UUID studentId,
        boolean enabled,
        boolean currentlyEnabled,
        UUID enabledByUserId,
        OffsetDateTime enabledAt,
        OffsetDateTime disabledAt,
        OffsetDateTime expiresAt,
        String notes,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
