package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeAccessView;
import com.uce.brainForge.backEnd.learning.domain.model.PracticeAccess;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record PracticeAccessResponse(
        UUID id,
        UUID practiceId,
        UUID studentId,
        boolean enabled,
        boolean currentlyEnabled,
        UUID enabledByUserId,
        OffsetDateTime enabledAt,
        OffsetDateTime disabledAt,
        OffsetDateTime expiresAt,
        String notes,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static PracticeAccessResponse fromDomain(PracticeAccess d) {
        return new PracticeAccessResponse(
                d.getId(), d.getPracticeId(), d.getStudentId(), d.isEnabled(),
                d.isCurrentlyEnabled(OffsetDateTime.now(ZoneOffset.UTC)),
                d.getEnabledByUserId(), d.getEnabledAt(), d.getDisabledAt(),
                d.getExpiresAt(), d.getNotes(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static PracticeAccessResponse fromView(PracticeAccessView v) {
        return new PracticeAccessResponse(
                v.id(), v.practiceId(), v.studentId(), v.enabled(), v.currentlyEnabled(),
                v.enabledByUserId(), v.enabledAt(), v.disabledAt(), v.expiresAt(),
                v.notes(), v.createdAt(), v.updatedAt()
        );
    }
}
