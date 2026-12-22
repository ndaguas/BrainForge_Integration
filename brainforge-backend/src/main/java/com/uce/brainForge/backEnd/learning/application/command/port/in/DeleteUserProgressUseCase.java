package com.uce.brainForge.backEnd.learning.application.command.port.in;

import java.util.UUID;

public interface DeleteUserProgressUseCase {
    void execute(UUID progressId);
}
