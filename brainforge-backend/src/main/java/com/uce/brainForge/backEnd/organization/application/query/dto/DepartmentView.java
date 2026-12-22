package com.uce.brainForge.backEnd.organization.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DepartmentView(
        UUID id,
        UUID institutionId,
        String name,
        String code,
        String responsible,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
