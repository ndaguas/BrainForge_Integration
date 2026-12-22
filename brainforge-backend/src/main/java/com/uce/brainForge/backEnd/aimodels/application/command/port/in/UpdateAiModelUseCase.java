package com.uce.brainForge.backEnd.aimodels.application.command.port.in;

import com.uce.brainForge.backEnd.aimodels.application.command.dto.UpdateAiModelCommand;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;

public interface UpdateAiModelUseCase {
    AiModel execute(UpdateAiModelCommand command);
}
