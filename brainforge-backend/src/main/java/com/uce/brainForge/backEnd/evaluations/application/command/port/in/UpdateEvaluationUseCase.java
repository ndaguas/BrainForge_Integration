package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.application.command.dto.UpdateEvaluationCommand;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;

public interface UpdateEvaluationUseCase {
    Evaluation execute(UpdateEvaluationCommand command);
}
