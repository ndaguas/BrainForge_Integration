package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request;

import java.time.OffsetDateTime;

public record PracticeAccessActionRequest(
        Boolean enabled,
        OffsetDateTime expiresAt,
        String notes
) {
}
