package com.uce.brainForge.backEnd.learning.application.command.port.in;

import com.uce.brainForge.backEnd.learning.application.command.dto.UpsertUserProgressCommand;
import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;

public interface UpsertUserProgressUseCase {
    UserProgress execute(UpsertUserProgressCommand command);
}
