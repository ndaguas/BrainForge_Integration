package com.uce.brainForge.backEnd.identity.application.command.port.in;

public interface LogoutUseCase {
    void execute(String refreshToken);
}
