package com.uce.brainForge.backEnd.aimodels.application.command.usecase;

import com.uce.brainForge.backEnd.aimodels.application.command.port.in.ChangeAiModelStatusUseCase;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;
import com.uce.brainForge.backEnd.aimodels.domain.repository.AiModelRepository;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ChangeAiModelStatusUseCaseImpl implements ChangeAiModelStatusUseCase {

    private final AiModelRepository aiModelRepository;

    public ChangeAiModelStatusUseCaseImpl(AiModelRepository aiModelRepository) {
        this.aiModelRepository = aiModelRepository;
    }

    @Override
    @Transactional
    public AiModel execute(UUID id, boolean active) {
        AiModel existing = aiModelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI_MODEL_NOT_FOUND", "AI model not found: " + id));
        return aiModelRepository.save(existing.changeStatus(active));
    }
}
