package com.uce.brainForge.backEnd.identity.application.query.port.in;

import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface GetUsersByIdsUseCase {
    List<UserView> execute(Collection<UUID> ids);
}
