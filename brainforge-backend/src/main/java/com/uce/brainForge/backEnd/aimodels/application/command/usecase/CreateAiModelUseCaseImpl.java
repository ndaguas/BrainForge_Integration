package com.uce.brainForge.backEnd.aimodels.application.command.usecase;

import com.uce.brainForge.backEnd.aimodels.application.command.dto.CreateAiModelCommand;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.CreateAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModel;
import com.uce.brainForge.backEnd.aimodels.domain.model.AiModelType;
import com.uce.brainForge.backEnd.aimodels.domain.repository.AiModelRepository;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import org.springframework.transaction.annotation.Transactional;

public class CreateAiModelUseCaseImpl implements CreateAiModelUseCase {

    private final AiModelRepository aiModelRepository;

    public CreateAiModelUseCaseImpl(AiModelRepository aiModelRepository) {
        this.aiModelRepository = aiModelRepository;
    }

    @Override
    @Transactional
    public AiModel execute(CreateAiModelCommand command) {
        AiModelType type = AiModelType.fromDbValue(command.modelType());
        AiModel candidate = AiModel.createNew(
                command.name(), type, command.version(), command.framework(),
                command.description(), command.artifactUri(), command.artifactHash(),
                command.configuration(), command.metrics(), command.createdByUserId());
        aiModelRepository.findByNameAndVersion(candidate.getName(), candidate.getVersion()).ifPresent(existing -> {
            throw new ResourceConflictException("AI_MODEL_EXISTS",
                    "AI model already exists with name and version: " + candidate.getName() + ":" + candidate.getVersion());
        });
        return aiModelRepository.save(candidate);
    }
}
