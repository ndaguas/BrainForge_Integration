package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.application.command.dto.SubmitActivityAttemptCommand;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;

public interface SubmitActivityAttemptUseCase {
    ActivityAttempt execute(SubmitActivityAttemptCommand command);
}
