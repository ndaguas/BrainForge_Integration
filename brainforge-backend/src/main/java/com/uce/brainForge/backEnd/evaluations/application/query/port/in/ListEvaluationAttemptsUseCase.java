package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;

import java.util.List;
import java.util.UUID;

public interface ListEvaluationAttemptsUseCase {
    List<EvaluationAttemptView> execute(UUID evaluationId);
}
