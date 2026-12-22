package com.uce.brainForge.backEnd.identity.application.command.dto;

import com.uce.brainForge.backEnd.common.shared.UserRole;

import java.util.UUID;

public record UpdateUserPrivilegesCommand(
        UUID targetUserId,
        UserRole role,
        Boolean active
) {
}
