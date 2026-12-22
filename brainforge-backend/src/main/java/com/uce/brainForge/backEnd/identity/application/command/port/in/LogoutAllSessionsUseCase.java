package com.uce.brainForge.backEnd.identity.application.command.port.in;

import java.util.UUID;

public interface LogoutAllSessionsUseCase {
    void execute(UUID userId);
}
