package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;

import java.util.UUID;

public interface SelectActivityAnswerUseCase {
    ActivityAttempt execute(UUID attemptId, UUID studentId, String questionKey, Object answer);
}
