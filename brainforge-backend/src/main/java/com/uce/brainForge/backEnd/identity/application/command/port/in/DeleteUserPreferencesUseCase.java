package com.uce.brainForge.backEnd.identity.application.command.port.in;

import java.util.UUID;

public interface DeleteUserPreferencesUseCase {
    void execute(UUID userId);
}
