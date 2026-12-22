package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.command.dto.AuthTokensResult;

import java.util.UUID;

public record AuthTokensResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        UUID userId,
        String email,
        String fullName,
        UserRole role,
        boolean emailVerified,
        boolean passwordChangeRequired
) {
    public static AuthTokensResponse fromResult(AuthTokensResult r) {
        return new AuthTokensResponse(
                r.accessToken(), r.refreshToken(), r.tokenType(), r.expiresInSeconds(),
                r.userId(), r.email(), r.fullName(), r.role(),
                r.emailVerified(), r.passwordChangeRequired()
        );
    }
}
