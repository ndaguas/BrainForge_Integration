package com.uce.brainForge.backEnd.aimodels.application.query.usecase;

import com.uce.brainForge.backEnd.aimodels.application.query.dto.AiModelView;
import com.uce.brainForge.backEnd.aimodels.application.query.port.in.GetAiModelByIdUseCase;
import com.uce.brainForge.backEnd.aimodels.application.query.port.out.AiModelReadPort;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetAiModelByIdUseCaseImpl implements GetAiModelByIdUseCase {

    private final AiModelReadPort aiModelReadPort;

    public GetAiModelByIdUseCaseImpl(AiModelReadPort aiModelReadPort) {
        this.aiModelReadPort = aiModelReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public AiModelView execute(UUID id) {
        return aiModelReadPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AI_MODEL_NOT_FOUND", "AI model not found: " + id));
    }
}
