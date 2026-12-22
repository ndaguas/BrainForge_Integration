package com.uce.brainForge.backEnd.learning.application.command.port.in;

import java.util.UUID;

public interface RevokePracticeAccessByIdUseCase {
    void execute(UUID accessId, UUID actorUserId);
}
