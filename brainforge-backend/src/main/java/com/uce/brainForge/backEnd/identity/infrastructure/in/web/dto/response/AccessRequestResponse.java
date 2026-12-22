package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.identity.application.query.dto.AccessRequestView;
import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AccessRequestResponse(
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
    public static AccessRequestResponse fromDomain(AccessRequest d) {
        return new AccessRequestResponse(
                d.getId(), d.getUserId(), d.getInstitutionId(), d.getDepartmentId(),
                d.getStatus().toDbValue(), d.getTermsAcceptedAt(), d.getDecidedByUserId(),
                d.getDecidedAt(), d.getDecisionNote(), d.getCreatedAt()
        );
    }

    public static AccessRequestResponse fromView(AccessRequestView v) {
        return new AccessRequestResponse(
                v.id(), v.userId(), v.institutionId(), v.departmentId(),
                v.status(), v.termsAcceptedAt(), v.decidedByUserId(),
                v.decidedAt(), v.decisionNote(), v.createdAt()
        );
    }
}
