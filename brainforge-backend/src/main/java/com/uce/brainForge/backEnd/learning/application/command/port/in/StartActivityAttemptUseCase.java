package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;

import java.util.UUID;

public interface StartActivityAttemptUseCase {
    ActivityAttempt execute(UUID activityId, UUID studentId);
}
