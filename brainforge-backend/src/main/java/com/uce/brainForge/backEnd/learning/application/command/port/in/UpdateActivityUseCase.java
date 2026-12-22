package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.application.command.dto.UpdateActivityCommand;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;

public interface UpdateActivityUseCase {
    Activity execute(UpdateActivityCommand command);
}
