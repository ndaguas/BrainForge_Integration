package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;

import java.util.List;
import java.util.UUID;

public interface ListActivityAttemptsUseCase {
    List<ActivityAttemptView> execute(UUID activityId);
}
