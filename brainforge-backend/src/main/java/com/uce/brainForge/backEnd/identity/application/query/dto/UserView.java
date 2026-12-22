package com.uce.brainForge.backEnd.identity.application.query.dto;

import com.uce.brainForge.backEnd.common.shared.UserRole;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UserView(
        UUID id,
        String email,
        String fullName,
        UserRole role,
        UUID institutionId,
        UUID departmentId,
        String fotoPerfil,
        LocalDate birthDate,
        String gender,
        boolean active,
        boolean emailVerified,
        boolean passwordChangeRequired,
        OffsetDateTime lastLogin,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
}
