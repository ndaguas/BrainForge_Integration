package com.uce.brainForge.backEnd.aimodels.application.command.usecase;

import com.uce.brainForge.backEnd.aimodels.application.command.port.in.DeleteAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.domain.repository.AiModelRepository;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteAiModelUseCaseImpl implements DeleteAiModelUseCase {

    private final AiModelRepository aiModelRepository;

    public DeleteAiModelUseCaseImpl(AiModelRepository aiModelRepository) {
        this.aiModelRepository = aiModelRepository;
    }

    @Override
    @Transactional
    public void execute(UUID id) {
        if (!aiModelRepository.existsById(id)) {
            throw new ResourceNotFoundException("AI_MODEL_NOT_FOUND", "AI model not found: " + id);
        }
        aiModelRepository.deleteById(id);
    }
}
