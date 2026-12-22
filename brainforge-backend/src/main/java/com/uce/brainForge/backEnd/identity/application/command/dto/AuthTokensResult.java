package com.uce.brainForge.backEnd.identity.application.command.dto;

import com.uce.brainForge.backEnd.common.shared.UserRole;

import java.util.UUID;

public record AuthTokensResult(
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
}
