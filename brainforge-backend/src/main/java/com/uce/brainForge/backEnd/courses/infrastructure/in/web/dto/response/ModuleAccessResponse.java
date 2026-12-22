package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record ModuleAccessResponse(
        UUID id,
        UUID moduleId,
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
    public static ModuleAccessResponse fromDomain(ModuleAccess d) {
        return new ModuleAccessResponse(
                d.getId(), d.getModuleId(), d.getStudentId(), d.isEnabled(),
                d.isCurrentlyEnabled(OffsetDateTime.now(ZoneOffset.UTC)),
                d.getEnabledByUserId(), d.getEnabledAt(), d.getDisabledAt(),
                d.getExpiresAt(), d.getNotes(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }
}
