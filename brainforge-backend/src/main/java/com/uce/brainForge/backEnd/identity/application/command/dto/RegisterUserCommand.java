package com.uce.brainForge.backEnd.identity.application.command.dto;

import com.uce.brainForge.backEnd.common.shared.UserRole;

import java.time.LocalDate;
import java.util.UUID;

public record RegisterUserCommand(
        String email,
        String password,
        String fullName,
        UserRole role,
        UUID institutionId,
        UUID departmentId,
        String fotoPerfil,
        LocalDate birthDate,
        String gender,
        boolean skipEmailVerification,
        boolean passwordChangeRequired
) {
}
