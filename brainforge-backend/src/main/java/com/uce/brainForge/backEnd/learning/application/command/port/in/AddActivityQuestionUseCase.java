package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.domain.model.Activity;

import java.util.Map;
import java.util.UUID;

public interface AddActivityQuestionUseCase {
    Activity execute(UUID activityId, Map<String, Object> question);
}
