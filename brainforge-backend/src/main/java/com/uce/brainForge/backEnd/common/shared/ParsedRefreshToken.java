package com.uce.brainForge.backEnd.common.shared;

import java.time.OffsetDateTime;
import java.util.UUID;

public record ParsedRefreshToken(
        UUID jti,
        UUID familyId,
        UUID userId,
        String email,
        OffsetDateTime expiresAt
) {
}
