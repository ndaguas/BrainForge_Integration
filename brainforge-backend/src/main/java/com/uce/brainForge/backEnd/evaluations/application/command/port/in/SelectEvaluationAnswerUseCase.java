package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;

import java.util.UUID;

public interface SelectEvaluationAnswerUseCase {
    EvaluationAttempt execute(UUID attemptId, UUID studentId, String questionKey, Object answer);
}
