package com.uce.brainForge.backEnd.identity.application.query.port.in;

import java.util.UUID;

public interface CheckUserExistsUseCase {
    boolean execute(UUID id);
}
