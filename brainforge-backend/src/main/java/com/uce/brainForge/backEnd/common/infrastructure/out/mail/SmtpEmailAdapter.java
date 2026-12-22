package com.uce.brainForge.backEnd.common.infrastructure.out.mail;

import com.uce.brainForge.backEnd.common.application.port.out.EmailSender;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;

@Component
public class SmtpEmailAdapter implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(SmtpEmailAdapter.class);

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;
    private final String fromAddress;

    public SmtpEmailAdapter(JavaMailSender mailSender,
                            TemplateEngine templateEngine,
                            @Value("${spring.mail.username:no-reply@brainforge.local}") String fromAddress) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
        this.fromAddress = fromAddress;
    }

    @Override
    public void sendNotification(String to, String recipientName, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject(subject);

            Context context = new Context();
            context.setVariable("nombreUsuario", recipientName != null && !recipientName.isBlank() ? recipientName : "Usuario");
            context.setVariable("cuerpoMensaje", body != null ? body : "");

            String htmlContent = templateEngine.process("email-notificacion", context);
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException ex) {
            log.error("Failed to send notification email to {}", to, ex);
            throw new IllegalStateException("Failed to send notification email", ex);
        }
    }

    @Override
    public void sendOtpVerification(String to, String recipientName, String otpCode, int expirationMinutes) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject("BrainForge - Verification Code");

            Context context = new Context();
            context.setVariable("nombreUsuario", recipientName != null && !recipientName.isBlank() ? recipientName : "Usuario");
            context.setVariable("codigoOtp", otpCode);
            context.setVariable("tiempoExpiracionMinutos", expirationMinutes);

            String htmlContent = templateEngine.process("email-otp", context);
            helper.setText(htmlContent, true);
            mailSender.send(message);
        } catch (MessagingException ex) {
            log.error("Failed to send OTP email to {}", to, ex);
            throw new IllegalStateException("Failed to send OTP verification email", ex);
        }
    }
}
