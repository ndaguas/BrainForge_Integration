package com.uce.brainForge.backEnd.aimodels.application.command.port.in;

import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;

import java.util.UUID;

public interface ChangeAiModelStatusUseCase {
    AiModel execute(UUID id, boolean active);
}
