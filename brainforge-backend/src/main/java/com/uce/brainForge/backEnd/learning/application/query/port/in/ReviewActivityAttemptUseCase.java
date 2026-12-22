package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptReviewView;

import java.util.UUID;

public interface ReviewActivityAttemptUseCase {
    ActivityAttemptReviewView execute(UUID attemptId, AuthenticatedUser requester);
}
