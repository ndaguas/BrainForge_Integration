package com.uce.brainForge.backEnd.identity.application.command.port.in;

import com.uce.brainForge.backEnd.identity.application.command.dto.UpdateUserPrivilegesCommand;
import com.uce.brainForge.backEnd.identity.domain.model.User;

public interface UpdateUserPrivilegesUseCase {
    User execute(UpdateUserPrivilegesCommand command);
}
