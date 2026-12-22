package com.uce.brainForge.backEnd.identity.application.command.dto;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateUserProfileCommand(
        UUID userId,
        String fullName,
        UUID institutionId,
        UUID departmentId,
        String fotoPerfil,
        LocalDate birthDate,
        String gender
) {
}
