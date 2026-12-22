package com.uce.brainForge.backEnd.identity.application.command.dto;

import java.util.UUID;

public record SubmitAccessRequestCommand(
        UUID userId,
        UUID institutionId,
        UUID departmentId,
        boolean termsAccepted
) {
}
