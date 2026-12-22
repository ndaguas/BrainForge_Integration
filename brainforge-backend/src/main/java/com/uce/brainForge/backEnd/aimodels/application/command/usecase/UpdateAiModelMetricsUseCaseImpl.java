package com.uce.brainForge.backEnd.aimodels.application.command.usecase;

import com.uce.brainForge.backEnd.aimodels.application.command.port.in.UpdateAiModelMetricsUseCase;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;
import com.uce.brainForge.backEnd.aimodels.domain.repository.AiModelRepository;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

public class UpdateAiModelMetricsUseCaseImpl implements UpdateAiModelMetricsUseCase {

    private final AiModelRepository aiModelRepository;

    public UpdateAiModelMetricsUseCaseImpl(AiModelRepository aiModelRepository) {
        this.aiModelRepository = aiModelRepository;
    }

    @Override
    @Transactional
    public AiModel execute(UUID id, Map<String, Object> metrics) {
        AiModel existing = aiModelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI_MODEL_NOT_FOUND", "AI model not found: " + id));
        return aiModelRepository.save(existing.updateMetrics(metrics));
    }
}
