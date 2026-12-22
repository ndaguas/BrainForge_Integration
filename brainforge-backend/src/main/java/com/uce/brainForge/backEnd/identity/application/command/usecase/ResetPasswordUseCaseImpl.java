package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ResetPasswordUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class ResetPasswordUseCaseImpl implements ResetPasswordUseCase {

    private final UserRepository userRepository;
    private final OtpRepository otpRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordHasher passwordHasher;

    public ResetPasswordUseCaseImpl(UserRepository userRepository,
                                    OtpRepository otpRepository,
                                    RefreshTokenRepository refreshTokenRepository,
                                    PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.otpRepository = otpRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional(noRollbackFor = BusinessRuleException.class)
    public void execute(String rawEmail, String otpCode, String newPassword) {
        Email email = Email.of(rawEmail);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + email.value()));

        IdentityCommandSupport.validatePasswordStrength(newPassword);
        IdentityCommandSupport.validateAndConsumeOtp(user.getId(), OtpPurpose.PASSWORD_RESET, otpCode, otpRepository, passwordHasher);

        userRepository.save(user.updatePassword(passwordHasher.encode(newPassword)));
        refreshTokenRepository.revokeAllByUserId(user.getId());
    }
}
