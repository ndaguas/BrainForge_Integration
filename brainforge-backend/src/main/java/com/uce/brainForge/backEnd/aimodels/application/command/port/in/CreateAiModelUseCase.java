package com.uce.brainForge.backEnd.aimodels.application.command.port.in;

import com.uce.brainForge.backEnd.aimodels.application.command.dto.CreateAiModelCommand;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;

public interface CreateAiModelUseCase {
    AiModel execute(CreateAiModelCommand command);
}
