package com.uce.brainForge.backEnd.aimodels.application.query.port.in;

import java.util.UUID;

public interface CheckAiModelExistsUseCase {
    boolean execute(UUID id);
}
