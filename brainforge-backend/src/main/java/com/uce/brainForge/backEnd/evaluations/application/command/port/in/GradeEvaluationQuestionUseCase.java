package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.application.command.dto.GradeEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;

public interface GradeEvaluationQuestionUseCase {
    EvaluationAttempt execute(GradeEvaluationQuestionCommand command);
}
