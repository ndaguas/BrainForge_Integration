package com.uce.brainForge.backEnd.aimodels.application.command.port.in;

import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;

import java.util.Map;
import java.util.UUID;

public interface UpdateAiModelMetricsUseCase {
    AiModel execute(UUID id, Map<String, Object> metrics);
}
