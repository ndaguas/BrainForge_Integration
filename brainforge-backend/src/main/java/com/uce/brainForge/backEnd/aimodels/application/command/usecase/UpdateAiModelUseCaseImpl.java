package com.uce.brainForge.backEnd.aimodels.application.command.usecase;

import com.uce.brainForge.backEnd.aimodels.application.command.dto.UpdateAiModelCommand;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.UpdateAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModelType;
import com.uce.brainForge.backEnd.aimodels.domain.repository.AiModelRepository;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public class UpdateAiModelUseCaseImpl implements UpdateAiModelUseCase {

    private final AiModelRepository aiModelRepository;

    public UpdateAiModelUseCaseImpl(AiModelRepository aiModelRepository) {
        this.aiModelRepository = aiModelRepository;
    }

    @Override
    @Transactional
    public AiModel execute(UpdateAiModelCommand command) {
        AiModel existing = aiModelRepository.findById(command.id())
                .orElseThrow(() -> new ResourceNotFoundException("AI_MODEL_NOT_FOUND", "AI model not found: " + command.id()));
        AiModelType type = command.modelType() != null ? AiModelType.fromDbValue(command.modelType()) : existing.getModelType();
        AiModel updated = existing.updateDetails(
                command.name(), type, command.version(), command.framework(),
                command.description(), command.artifactUri(), command.artifactHash(),
                command.configuration(), command.metrics());
        aiModelRepository.findByNameAndVersion(updated.getName(), updated.getVersion())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ResourceConflictException("AI_MODEL_EXISTS",
                            "AI model already exists with name and version: " + updated.getName() + ":" + updated.getVersion());
                });
        return aiModelRepository.save(updated);
    }
}
