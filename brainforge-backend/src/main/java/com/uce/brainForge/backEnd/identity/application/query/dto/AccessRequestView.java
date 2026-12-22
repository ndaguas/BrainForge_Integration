package com.uce.brainForge.backEnd.identity.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AccessRequestView(
        UUID id,
        UUID userId,
        UUID institutionId,
        UUID departmentId,
        String status,
        OffsetDateTime termsAcceptedAt,
        UUID decidedByUserId,
        OffsetDateTime decidedAt,
        String decisionNote,
        OffsetDateTime createdAt
) {
}
