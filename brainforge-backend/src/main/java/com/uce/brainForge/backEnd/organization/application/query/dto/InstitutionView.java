package com.uce.brainForge.backEnd.organization.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record InstitutionView(
        UUID id,
        String name,
        String code,
        String campus,
        String country,
        String city,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
