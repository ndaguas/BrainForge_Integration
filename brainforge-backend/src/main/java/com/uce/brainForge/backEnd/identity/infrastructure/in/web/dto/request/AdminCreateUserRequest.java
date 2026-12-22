package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request;

import com.uce.brainForge.backEnd.common.shared.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record AdminCreateUserRequest(
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "password is required")
        @Size(min = 8, max = 128)
        String password,

        @NotBlank(message = "fullName is required")
        @Size(max = 150)
        String fullName,

        @NotNull(message = "role is required")
        UserRole role,

        UUID institutionId,
        UUID departmentId,
        String fotoPerfil,

        @Past(message = "birthDate must be in the past")
        LocalDate birthDate,

        @Size(max = 30)
        String gender,

        Boolean emailVerified,
        Boolean passwordChangeRequired
) {
}
