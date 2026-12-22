package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;

import java.util.UUID;

public interface GetActivityAttemptByIdUseCase {
    ActivityAttemptView execute(UUID attemptId, AuthenticatedUser requester);
}
