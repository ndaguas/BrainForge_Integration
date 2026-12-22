package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.EmailSender;
import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RequestPasswordResetUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class RequestPasswordResetUseCaseImpl implements RequestPasswordResetUseCase {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final PasswordHasher passwordHasher;
    private final EmailSender emailSender;

    public RequestPasswordResetUseCaseImpl(UserRepository userRepository,
                                           OtpRepository otpRepository,
                                           PasswordHasher passwordHasher,
                                           EmailSender emailSender) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordHasher = passwordHasher;
        this.emailSender = emailSender;
    }

    @Override
    @Transactional
    public void execute(String rawEmail) {
        Email email = Email.of(rawEmail);
        userRepository.findByEmail(email)
                .filter(User::isActive)
                .ifPresent(user -> IdentityCommandSupport.issueAndSendOtp(
                        user, OtpPurpose.PASSWORD_RESET, otpRepository, passwordHasher, emailSender
                ));
    }
}
