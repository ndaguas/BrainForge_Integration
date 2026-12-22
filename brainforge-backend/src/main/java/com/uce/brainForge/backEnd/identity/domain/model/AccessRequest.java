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
public class AccessRequest {

    private final UUID id;
    private final UUID userId;
    private final UUID institutionId;
    private final UUID departmentId;
    private final AccessRequestStatus status;
    private final OffsetDateTime termsAcceptedAt;
    private final UUID decidedByUserId;
    private final OffsetDateTime decidedAt;
    private final String decisionNote;
    private final OffsetDateTime createdAt;

    public static AccessRequest submit(UUID userId, UUID institutionId, UUID departmentId, boolean termsAccepted) {
        if (userId == null) {
            throw new BusinessRuleException("INVALID_ACCESS_REQUEST", "userId is required");
        }
        if (institutionId == null) {
            throw new BusinessRuleException("INVALID_ACCESS_REQUEST", "institutionId is required");
        }
        if (!termsAccepted) {
            throw new BusinessRuleException("TERMS_NOT_ACCEPTED", "Terms must be accepted to submit an access request");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return AccessRequest.builder()
                .id(null)
                .userId(userId)
                .institutionId(institutionId)
                .departmentId(departmentId)
                .status(AccessRequestStatus.PENDING)
                .termsAcceptedAt(now)
                .decidedByUserId(null)
                .decidedAt(null)
                .decisionNote("")
                .createdAt(now)
                .build();
    }

    public AccessRequest approve(UUID decidedByUserId, String note) {
        ensurePending();
        if (decidedByUserId == null) {
            throw new BusinessRuleException("INVALID_ACCESS_REQUEST", "decidedByUserId is required");
        }
        return this.toBuilder()
                .status(AccessRequestStatus.APPROVED)
                .decidedByUserId(decidedByUserId)
                .decidedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .decisionNote(note != null ? note.trim() : "")
                .build();
    }

    public AccessRequest reject(UUID decidedByUserId, String note) {
        ensurePending();
        if (decidedByUserId == null) {
            throw new BusinessRuleException("INVALID_ACCESS_REQUEST", "decidedByUserId is required");
        }
        if (note == null || note.isBlank()) {
            throw new BusinessRuleException("DECISION_NOTE_REQUIRED", "A rejection reason is required");
        }
        return this.toBuilder()
                .status(AccessRequestStatus.REJECTED)
                .decidedByUserId(decidedByUserId)
                .decidedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .decisionNote(note.trim())
                .build();
    }

    private void ensurePending() {
        if (this.status != AccessRequestStatus.PENDING) {
            throw new BusinessRuleException("ACCESS_REQUEST_ALREADY_DECIDED",
                    "Access request has already been decided with status: " + this.status.toDbValue());
        }
    }
}
