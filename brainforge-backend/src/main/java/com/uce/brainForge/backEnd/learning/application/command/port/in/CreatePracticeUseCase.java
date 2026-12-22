package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.application.command.dto.CreatePracticeCommand;
import com.uce.brainForge.backEnd.learning.domain.model.Practice;

public interface CreatePracticeUseCase {
    Practice execute(CreatePracticeCommand command);
}
