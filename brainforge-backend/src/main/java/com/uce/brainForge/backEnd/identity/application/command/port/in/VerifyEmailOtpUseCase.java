package com.uce.brainForge.backEnd.identity.application.command.port.in;

public interface VerifyEmailOtpUseCase {
    void execute(String email, String otpCode);
}
