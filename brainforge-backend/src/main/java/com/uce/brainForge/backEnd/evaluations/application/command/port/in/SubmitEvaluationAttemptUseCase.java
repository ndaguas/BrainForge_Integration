package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.application.command.dto.SubmitEvaluationAttemptCommand;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;

public interface SubmitEvaluationAttemptUseCase {
    EvaluationAttempt execute(SubmitEvaluationAttemptCommand command);
}
