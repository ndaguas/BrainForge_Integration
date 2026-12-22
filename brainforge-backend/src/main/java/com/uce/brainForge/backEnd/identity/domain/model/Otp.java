package com.uce.brainForge.backEnd.identity.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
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
public class Otp {

    public static final int MAX_ATTEMPTS = 5;

    private final UUID id;
    private final UUID userId;
    private final String codeHash;
    private final OtpPurpose purpose;
    private final OffsetDateTime expiresAt;
    private final boolean used;
    private final int attempts;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static Otp createNew(UUID userId, String codeHash, OtpPurpose purpose, int expirationMinutes) {
        if (userId == null) {
            throw new BusinessRuleException("INVALID_OTP", "userId is required");
        }
        if (codeHash == null || codeHash.isBlank()) {
            throw new BusinessRuleException("INVALID_OTP", "OTP code hash must not be blank");
        }
        if (purpose == null) {
            throw new BusinessRuleException("INVALID_OTP", "OTP purpose is required");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return Otp.builder()
                .id(null)
                .userId(userId)
                .codeHash(codeHash)
                .purpose(purpose)
                .expiresAt(now.plusMinutes(expirationMinutes))
                .used(false)
                .attempts(0)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public boolean isExpired() {
        return expiresAt == null || OffsetDateTime.now(ZoneOffset.UTC).isAfter(expiresAt);
    }

    public boolean isMaxAttemptsExceeded() {
        return attempts >= MAX_ATTEMPTS;
    }

    public Otp registerFailedAttempt() {
        int nextAttempts = this.attempts + 1;
        boolean exhausted = nextAttempts >= MAX_ATTEMPTS;
        return this.toBuilder()
                .attempts(nextAttempts)
                .used(this.used || exhausted)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Otp markAsUsed() {
        return this.toBuilder()
                .used(true)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }
}
