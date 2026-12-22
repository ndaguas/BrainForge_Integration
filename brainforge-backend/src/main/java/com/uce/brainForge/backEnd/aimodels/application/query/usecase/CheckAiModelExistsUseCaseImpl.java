package com.uce.brainForge.backEnd.aimodels.application.query.usecase;

import com.uce.brainForge.backEnd.aimodels.application.query.port.in.CheckAiModelExistsUseCase;
import com.uce.brainForge.backEnd.aimodels.application.query.port.out.AiModelReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class CheckAiModelExistsUseCaseImpl implements CheckAiModelExistsUseCase {

    private final AiModelReadPort aiModelReadPort;

    public CheckAiModelExistsUseCaseImpl(AiModelReadPort aiModelReadPort) {
        this.aiModelReadPort = aiModelReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean execute(UUID id) {
        return id != null && aiModelReadPort.existsById(id);
    }
}
