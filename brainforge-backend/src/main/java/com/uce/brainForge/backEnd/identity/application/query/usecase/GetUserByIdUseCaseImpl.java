package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUserByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetUserByIdUseCaseImpl implements GetUserByIdUseCase {

    private final UserReadPort userReadPort;

    public GetUserByIdUseCaseImpl(UserReadPort userReadPort) {
        this.userReadPort = userReadPort;
    }

    @Override
    public UserView execute(UUID id) {
        return userReadPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + id));
    }
}
