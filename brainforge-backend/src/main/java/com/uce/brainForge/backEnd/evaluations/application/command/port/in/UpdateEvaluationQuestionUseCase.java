package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.application.command.dto.UpdateEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;

public interface UpdateEvaluationQuestionUseCase {
    EvaluationQuestion execute(UpdateEvaluationQuestionCommand command);
}
