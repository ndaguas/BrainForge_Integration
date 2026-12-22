package com.uce.brainForge.backEnd.identity.application.command.port.in;

import com.uce.brainForge.backEnd.identity.application.command.dto.UpdateUserProfileCommand;
import com.uce.brainForge.backEnd.identity.domain.model.User;

public interface UpdateUserProfileUseCase {
    User execute(UpdateUserProfileCommand command);
}
