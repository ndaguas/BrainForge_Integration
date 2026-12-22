package com.uce.brainForge.backEnd.aimodels.application.query.port.in;

import com.uce.brainForge.backEnd.aimodels.application.query.dto.AiModelView;

import java.util.UUID;

public interface GetAiModelByIdUseCase {
    AiModelView execute(UUID id);
}
