package com.uce.brainForge.backEnd.learning.application.command.port.in;

import java.util.UUID;

public interface DeletePracticeUseCase {
    void execute(UUID practiceId);
}
