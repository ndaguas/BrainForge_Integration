package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;

import java.util.UUID;

public interface AddEvaluationQuestionOptionUseCase {
    EvaluationQuestionOption execute(UUID evaluationId, UUID questionId, String optionKey, String optionText, boolean correct, Integer orderIndex);
}
