package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateProfileRequest(
        @NotBlank(message = "fullName is required")
        @Size(max = 150)
        String fullName,

        UUID institutionId,
        UUID departmentId,
        String fotoPerfil,

        @Past(message = "birthDate must be in the past")
        LocalDate birthDate,

        @Size(max = 30)
        String gender
) {
}
