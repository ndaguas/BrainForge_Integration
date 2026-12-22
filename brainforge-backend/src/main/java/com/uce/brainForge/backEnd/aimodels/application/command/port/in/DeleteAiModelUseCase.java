package com.uce.brainForge.backEnd.aimodels.application.command.port.in;

import java.util.UUID;

public interface DeleteAiModelUseCase {
    void execute(UUID id);
}
