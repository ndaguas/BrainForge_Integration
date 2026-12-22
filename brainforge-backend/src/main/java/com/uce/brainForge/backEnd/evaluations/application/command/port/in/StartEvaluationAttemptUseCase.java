package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;

import java.util.UUID;

public interface StartEvaluationAttemptUseCase {
    EvaluationAttempt execute(UUID evaluationId, UUID studentId, String accessCode, String pinCode);
}
