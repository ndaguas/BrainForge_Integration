package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import java.util.UUID;

public interface DeleteEvaluationAttemptUseCase {
    void execute(UUID attemptId);
}
