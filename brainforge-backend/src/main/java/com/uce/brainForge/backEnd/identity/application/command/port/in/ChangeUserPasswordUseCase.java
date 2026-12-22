package com.uce.brainForge.backEnd.identity.application.command.port.in;

import java.util.UUID;

public interface ChangeUserPasswordUseCase {
    void execute(UUID userId, String currentPassword, String newPassword);
}
