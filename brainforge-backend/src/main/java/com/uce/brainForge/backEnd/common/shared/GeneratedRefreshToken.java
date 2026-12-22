package com.uce.brainForge.backEnd.common.shared;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GeneratedRefreshToken(
        String rawToken,
        String tokenHash,
        UUID jti,
        UUID familyId,
        OffsetDateTime expiresAt
) {
}
