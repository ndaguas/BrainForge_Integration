package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUsersByIdsUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class GetUsersByIdsUseCaseImpl implements GetUsersByIdsUseCase {

    private final UserReadPort userReadPort;

    public GetUsersByIdsUseCaseImpl(UserReadPort userReadPort) {
        this.userReadPort = userReadPort;
    }

    @Override
    public List<UserView> execute(Collection<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return userReadPort.findAllByIds(ids);
    }
}
