package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.EmailSender;
import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ResendVerificationOtpUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class ResendVerificationOtpUseCaseImpl implements ResendVerificationOtpUseCase {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final PasswordHasher passwordHasher;
    private final EmailSender emailSender;

    public ResendVerificationOtpUseCaseImpl(UserRepository userRepository,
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
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + email.value()));

        if (user.isEmailVerified()) {
            throw new ResourceConflictException("EMAIL_ALREADY_VERIFIED", "User email is already verified");
        }
        IdentityCommandSupport.issueAndSendOtp(user, OtpPurpose.EMAIL_VERIFICATION, otpRepository, passwordHasher, emailSender);
    }
}
