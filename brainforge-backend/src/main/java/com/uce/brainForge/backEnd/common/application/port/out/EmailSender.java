package com.uce.brainForge.backEnd.common.application.port.out;

public interface EmailSender {
    void sendNotification(String to, String recipientName, String subject, String body);

    void sendOtpVerification(String to, String recipientName, String otpCode, int expirationMinutes);
}
