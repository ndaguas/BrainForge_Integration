package com.uce.brainForge.backEnd.organization.application.query.dto;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AcademicPeriodView(
        UUID id,
        UUID institutionId,
        String code,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        boolean visible,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
