package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.application.command.dto.UpdatePracticeCommand;
import com.uce.brainForge.backEnd.learning.domain.model.Practice;

public interface UpdatePracticeUseCase {
    Practice execute(UpdatePracticeCommand command);
}
