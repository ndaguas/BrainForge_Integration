package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;

import java.util.UUID;

public interface UpdateEvaluationQuestionOptionUseCase {
    EvaluationQuestionOption execute(UUID evaluationId, UUID questionId, UUID optionId, String optionKey, String optionText, Boolean correct, Integer orderIndex);
}
