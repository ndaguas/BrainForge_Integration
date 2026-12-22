package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptReviewView;

import java.util.UUID;

public interface ReviewEvaluationAttemptUseCase {
    EvaluationAttemptReviewView execute(UUID attemptId, AuthenticatedUser requester);
}
