package com.uce.brainForge.backEnd.identity.application.command.port.in;

import com.uce.brainForge.backEnd.identity.application.command.dto.RegisterUserCommand;
import com.uce.brainForge.backEnd.identity.domain.model.User;

public interface RegisterUserUseCase {
    User execute(RegisterUserCommand command);
}
