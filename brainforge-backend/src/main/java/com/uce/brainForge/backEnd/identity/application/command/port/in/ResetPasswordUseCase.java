package com.uce.brainForge.backEnd.identity.application.command.port.in;

public interface ResetPasswordUseCase {
    void execute(String email, String otpCode, String newPassword);
}
