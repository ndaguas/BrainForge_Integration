package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAllowedStudent;

import java.util.List;
import java.util.UUID;

public interface AddEvaluationAllowedStudentsUseCase {
    List<EvaluationAllowedStudent> execute(UUID evaluationId, List<UUID> studentIds);
}
