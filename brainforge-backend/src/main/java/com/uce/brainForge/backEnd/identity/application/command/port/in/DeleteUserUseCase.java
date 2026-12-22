package com.uce.brainForge.backEnd.identity.application.command.port.in;

import java.util.UUID;

public interface DeleteUserUseCase {
    void execute(UUID targetUserId, UUID requesterUserId);
}
