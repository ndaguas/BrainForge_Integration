package com.uce.brainForge.backEnd.common.application.port.out;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.GeneratedRefreshToken;
import com.uce.brainForge.backEnd.common.shared.ParsedRefreshToken;

import java.util.UUID;

public interface TokenServicePort {
    String generateAccessToken(AuthenticatedUser user);

    GeneratedRefreshToken generateRefreshToken(AuthenticatedUser user, UUID existingFamilyId);

    ParsedRefreshToken parseRefreshToken(String refreshToken);

    String hashToken(String rawToken);

    long getAccessExpirationSeconds();
}
