package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import java.util.UUID;

public interface RemoveEvaluationAllowedStudentUseCase {
    void execute(UUID evaluationId, UUID studentId);
}
