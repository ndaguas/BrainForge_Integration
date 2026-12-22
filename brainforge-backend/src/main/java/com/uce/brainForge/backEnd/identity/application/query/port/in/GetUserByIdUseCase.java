package com.uce.brainForge.backEnd.identity.application.query.port.in;

import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;

import java.util.UUID;

public interface GetUserByIdUseCase {
    UserView execute(UUID id);
}
