package com.uce.brainForge.backEnd.analytics.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserReportRowView(
        UUID userId,
        String fullName,
        String email,
        String role,
        String institutionName,
        String departmentName,
        boolean active,
        boolean emailVerified,
        OffsetDateTime lastLogin,
        OffsetDateTime createdAt
) {
}
