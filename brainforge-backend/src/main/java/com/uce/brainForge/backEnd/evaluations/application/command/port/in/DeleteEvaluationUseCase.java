package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import java.util.UUID;

public interface DeleteEvaluationUseCase {
    void execute(UUID evaluationId);
}
