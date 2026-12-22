package com.uce.brainForge.backEnd.learning.application.command.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SetPracticeAccessCommand(
        UUID practiceId,
        UUID studentId,
        boolean enabled,
        UUID actorUserId,
        OffsetDateTime expiresAt,
        String notes
) {
}
