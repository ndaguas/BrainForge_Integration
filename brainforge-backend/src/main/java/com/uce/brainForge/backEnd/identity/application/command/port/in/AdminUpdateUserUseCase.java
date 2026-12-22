package com.uce.brainForge.backEnd.identity.application.command.port.in;

import com.uce.brainForge.backEnd.identity.application.command.dto.AdminUpdateUserCommand;
import com.uce.brainForge.backEnd.identity.domain.model.User;

public interface AdminUpdateUserUseCase {
    User execute(AdminUpdateUserCommand command);
}
