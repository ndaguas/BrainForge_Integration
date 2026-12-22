package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request;

import java.time.OffsetDateTime;

public record ModuleAccessActionRequest(
        Boolean enabled,
        OffsetDateTime expiresAt,
        String notes
) {
}
