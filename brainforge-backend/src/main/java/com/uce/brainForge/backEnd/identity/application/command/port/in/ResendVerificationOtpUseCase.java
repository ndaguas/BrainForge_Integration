package com.uce.brainForge.backEnd.identity.application.command.port.in;

public interface ResendVerificationOtpUseCase {
    void execute(String email);
}
