package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;

import java.math.BigDecimal;
import java.util.UUID;

public interface GradeEvaluationAttemptUseCase {
    EvaluationAttempt execute(UUID attemptId, BigDecimal score, Integer correctCount, Integer totalCount);
}
