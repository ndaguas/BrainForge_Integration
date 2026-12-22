package com.uce.brainForge.backEnd.learning.domain.model;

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
public class PracticeAccess {

    private final UUID id;
    private final UUID practiceId;
    private final UUID studentId;
    private final boolean enabled;
    private final UUID enabledByUserId;
    private final OffsetDateTime enabledAt;
    private final OffsetDateTime disabledAt;
    private final OffsetDateTime expiresAt;
    private final String notes;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static PracticeAccess createGranted(UUID practiceId,
                                               UUID studentId,
                                               UUID enabledByUserId,
                                               OffsetDateTime expiresAt,
                                               String notes) {
        validateIds(practiceId, studentId, enabledByUserId);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        validateExpiration(now, expiresAt);
        return PracticeAccess.builder()
                .id(null)
                .practiceId(practiceId)
                .studentId(studentId)
                .enabled(true)
                .enabledByUserId(enabledByUserId)
                .enabledAt(now)
                .disabledAt(null)
                .expiresAt(expiresAt)
                .notes(notes)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public static PracticeAccess createRevoked(UUID practiceId,
                                               UUID studentId,
                                               UUID revokedByUserId,
                                               String notes) {
        validateIds(practiceId, studentId, revokedByUserId);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return PracticeAccess.builder()
                .id(null)
                .practiceId(practiceId)
                .studentId(studentId)
                .enabled(false)
                .enabledByUserId(revokedByUserId)
                .enabledAt(null)
                .disabledAt(now)
                .expiresAt(null)
                .notes(notes)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public PracticeAccess grant(UUID grantedByUserId, OffsetDateTime expiresAt, String notes) {
        if (grantedByUserId == null) {
            throw new BusinessRuleException("INVALID_PRACTICE_ACCESS", "enabledByUserId is required");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        validateExpiration(now, expiresAt);
        return this.toBuilder()
                .enabled(true)
                .enabledByUserId(grantedByUserId)
                .enabledAt(now)
                .disabledAt(null)
                .expiresAt(expiresAt)
                .notes(notes)
                .updatedAt(now)
                .build();
    }

    public PracticeAccess revoke(UUID revokedByUserId, String notes) {
        if (revokedByUserId == null) {
            throw new BusinessRuleException("INVALID_PRACTICE_ACCESS", "enabledByUserId is required");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return this.toBuilder()
                .enabled(false)
                .enabledByUserId(revokedByUserId)
                .disabledAt(now)
                .notes(notes != null ? notes : this.notes)
                .updatedAt(now)
                .build();
    }

    public boolean isCurrentlyEnabled(OffsetDateTime referenceTime) {
        OffsetDateTime now = referenceTime != null ? referenceTime : OffsetDateTime.now(ZoneOffset.UTC);
        return enabled
                && (expiresAt == null || expiresAt.isAfter(now))
                && (disabledAt == null || disabledAt.isAfter(now));
    }

    private static void validateIds(UUID practiceId, UUID studentId, UUID actorUserId) {
        if (practiceId == null || studentId == null || actorUserId == null) {
            throw new BusinessRuleException("INVALID_PRACTICE_ACCESS", "practiceId, studentId, and enabledByUserId are required");
        }
    }

    private static void validateExpiration(OffsetDateTime enabledAt, OffsetDateTime expiresAt) {
        if (expiresAt != null && expiresAt.isBefore(enabledAt)) {
            throw new BusinessRuleException("INVALID_EXPIRATION_DATE", "expiresAt must be on or after enabledAt");
        }
    }
}
