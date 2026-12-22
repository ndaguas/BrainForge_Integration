package com.uce.brainForge.backEnd.identity.application.command.port.in;

public interface RequestPasswordResetUseCase {
    void execute(String email);
}
