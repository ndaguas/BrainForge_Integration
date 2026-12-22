package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.application.command.dto.CreateEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;

public interface CreateEvaluationQuestionUseCase {
    EvaluationQuestion execute(CreateEvaluationQuestionCommand command);
}
