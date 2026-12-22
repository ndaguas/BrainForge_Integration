package com.uce.brainForge.backEnd.courses.application.command.dto;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SetModuleAccessCommand(
        UUID courseId,
        UUID moduleId,
        UUID studentId,
        boolean enabled,
        OffsetDateTime expiresAt,
        String notes,
        AuthenticatedUser requester
) {
}
