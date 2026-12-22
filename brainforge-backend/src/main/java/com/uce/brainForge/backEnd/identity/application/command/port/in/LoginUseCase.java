package com.uce.brainForge.backEnd.identity.application.command.port.in;

import com.uce.brainForge.backEnd.identity.application.command.dto.AuthTokensResult;

public interface LoginUseCase {
    AuthTokensResult execute(String email, String rawPassword);
}
