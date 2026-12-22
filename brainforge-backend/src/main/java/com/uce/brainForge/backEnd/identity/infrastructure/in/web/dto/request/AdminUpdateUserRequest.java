package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request;

import com.uce.brainForge.backEnd.common.shared.UserRole;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record AdminUpdateUserRequest(
        @Size(min = 2, max = 150) String fullName,
        UserRole role,
        UUID institutionId,
        UUID departmentId,
        String fotoPerfil,
        LocalDate birthDate,
        String gender,
        Boolean active
) {
}
