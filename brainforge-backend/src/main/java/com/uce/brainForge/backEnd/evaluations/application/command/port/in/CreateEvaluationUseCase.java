package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.application.command.dto.CreateEvaluationCommand;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;

public interface CreateEvaluationUseCase {
    Evaluation execute(CreateEvaluationCommand command);
}
