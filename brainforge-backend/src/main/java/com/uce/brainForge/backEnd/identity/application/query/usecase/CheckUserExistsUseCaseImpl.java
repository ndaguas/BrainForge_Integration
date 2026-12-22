package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.identity.application.query.port.in.CheckUserExistsUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class CheckUserExistsUseCaseImpl implements CheckUserExistsUseCase {

    private final UserReadPort userReadPort;

    public CheckUserExistsUseCaseImpl(UserReadPort userReadPort) {
        this.userReadPort = userReadPort;
    }

    @Override
    public boolean execute(UUID id) {
        return id != null && userReadPort.existsById(id);
    }
}
