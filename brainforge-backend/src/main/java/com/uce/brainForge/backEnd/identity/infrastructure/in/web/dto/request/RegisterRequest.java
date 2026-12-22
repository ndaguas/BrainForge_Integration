package com.uce.brainForge.backEnd.identity.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.UUID;

public record RegisterRequest(
        @NotBlank(message = "email is required")
        @Email(message = "email must be a valid email address")
        @Size(max = 255)
        String email,

        @NotBlank(message = "password is required")
        @Size(min = 8, max = 128, message = "password must be between 8 and 128 characters")
        String password,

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
