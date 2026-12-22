package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.domain.model.Activity;

import java.io.InputStream;
import java.util.UUID;

public interface ImportActivityQuestionsUseCase {
    Activity execute(UUID activityId, InputStream content, String filename);
}
