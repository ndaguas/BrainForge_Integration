package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptQuestionsView;

import java.util.UUID;

public interface LoadEvaluationAttemptQuestionsUseCase {
    EvaluationAttemptQuestionsView execute(UUID attemptId, UUID studentId);
}
