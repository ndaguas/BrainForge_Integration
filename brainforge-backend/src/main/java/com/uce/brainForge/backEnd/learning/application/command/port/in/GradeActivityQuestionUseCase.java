package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.application.command.dto.GradeActivityQuestionCommand;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;

public interface GradeActivityQuestionUseCase {
    ActivityAttempt execute(GradeActivityQuestionCommand command);
}
