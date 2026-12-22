package com.uce.brainForge.backEnd.identity.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;

import java.util.UUID;

public interface GetAuthorizedUserByIdUseCase {
    UserView execute(UUID targetUserId, AuthenticatedUser requester);
}
