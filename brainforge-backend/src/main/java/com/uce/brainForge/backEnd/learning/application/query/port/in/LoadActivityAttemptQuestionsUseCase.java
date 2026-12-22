package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptQuestionsView;

import java.util.UUID;

public interface LoadActivityAttemptQuestionsUseCase {
    ActivityAttemptQuestionsView execute(UUID attemptId, UUID studentId);
}
