package com.uce.brainForge.backEnd.identity.domain.model;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class RefreshToken {

    private final UUID id;
    private final UUID jti;
    private final UUID familyId;
    private final UUID userId;
    private final String tokenHash;
    private final OffsetDateTime expiresAt;
    private final boolean revoked;
    private final OffsetDateTime revokedAt;
    private final UUID replacedByJti;
    private final OffsetDateTime createdAt;

    public static RefreshToken createNew(UUID jti,
                                         UUID familyId,
                                         UUID userId,
                                         String tokenHash,
                                         OffsetDateTime expiresAt) {
        return RefreshToken.builder()
                .id(null)
                .jti(jti)
                .familyId(familyId)
                .userId(userId)
                .tokenHash(tokenHash)
                .expiresAt(expiresAt)
                .revoked(false)
                .revokedAt(null)
                .replacedByJti(null)
                .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public boolean isExpired() {
        return expiresAt == null || OffsetDateTime.now(ZoneOffset.UTC).isAfter(expiresAt);
    }

    public boolean isActive() {
        return !revoked && !isExpired();
    }

    public RefreshToken revoke(UUID replacedByJti) {
        return this.toBuilder()
                .revoked(true)
                .revokedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .replacedByJti(replacedByJti)
                .build();
    }
}
