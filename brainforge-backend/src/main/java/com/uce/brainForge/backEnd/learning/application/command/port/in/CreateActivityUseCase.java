package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.application.command.dto.CreateActivityCommand;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;

public interface CreateActivityUseCase {
    Activity execute(CreateActivityCommand command);
}
