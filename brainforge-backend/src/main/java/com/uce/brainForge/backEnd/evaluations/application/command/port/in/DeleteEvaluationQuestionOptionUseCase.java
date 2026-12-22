package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import java.util.UUID;

public interface DeleteEvaluationQuestionOptionUseCase {
    void execute(UUID evaluationId, UUID questionId, UUID optionId);
}
