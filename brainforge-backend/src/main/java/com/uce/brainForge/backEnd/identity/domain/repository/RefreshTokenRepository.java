package com.uce.brainForge.backEnd.identity.domain.repository;

import com.uce.brainForge.backEnd.identity.domain.model.RefreshToken;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface RefreshTokenRepository {
    RefreshToken save(RefreshToken refreshToken);

    Optional<RefreshToken> findByJti(UUID jti);

    Optional<RefreshToken> findByTokenHash(String tokenHash);

    void revokeAllByFamilyId(UUID familyId);

    void revokeAllByUserId(UUID userId);

    void deleteExpiredBefore(OffsetDateTime cutoff);
}
