package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ChangeUserPasswordUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ChangeUserPasswordUseCaseImpl implements ChangeUserPasswordUseCase {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordHasher passwordHasher;

    public ChangeUserPasswordUseCaseImpl(UserRepository userRepository,
                                         RefreshTokenRepository refreshTokenRepository,
                                         PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public void execute(UUID userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + userId));

        if (!passwordHasher.matches(currentPassword, user.getPasswordHash())) {
            throw new BusinessRuleException("INVALID_CURRENT_PASSWORD", "Current password is incorrect");
        }
        IdentityCommandSupport.validatePasswordStrength(newPassword);
        if (passwordHasher.matches(newPassword, user.getPasswordHash())) {
            throw new BusinessRuleException("SAME_PASSWORD", "New password must be different from current password");
        }

        userRepository.save(user.updatePassword(passwordHasher.encode(newPassword)));
        refreshTokenRepository.revokeAllByUserId(userId);
    }
}
