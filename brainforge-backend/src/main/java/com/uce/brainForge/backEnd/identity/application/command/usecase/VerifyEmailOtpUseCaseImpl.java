package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.port.in.VerifyEmailOtpUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class VerifyEmailOtpUseCaseImpl implements VerifyEmailOtpUseCase {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final PasswordHasher passwordHasher;

    public VerifyEmailOtpUseCaseImpl(UserRepository userRepository,
                                     OtpRepository otpRepository,
                                     PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional(noRollbackFor = BusinessRuleException.class)
    public void execute(String rawEmail, String otpCode) {
        Email email = Email.of(rawEmail);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + email.value()));

        if (user.isEmailVerified()) {
            throw new ResourceConflictException("EMAIL_ALREADY_VERIFIED", "User email is already verified");
        }

        IdentityCommandSupport.validateAndConsumeOtp(user.getId(), OtpPurpose.EMAIL_VERIFICATION, otpCode, otpRepository, passwordHasher);
        userRepository.save(user.verifyEmail());
    }
}
