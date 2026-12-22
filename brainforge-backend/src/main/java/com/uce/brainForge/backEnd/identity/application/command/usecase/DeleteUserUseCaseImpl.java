package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.command.port.in.DeleteUserUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteUserUseCaseImpl implements DeleteUserUseCase {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public DeleteUserUseCaseImpl(UserRepository userRepository,
                                 RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    @Transactional
    public void execute(UUID targetUserId, UUID requesterUserId) {
        if (targetUserId.equals(requesterUserId)) {
            throw new BusinessRuleException("SELF_DELETE_FORBIDDEN", "Administrators cannot delete their own account");
        }
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + targetUserId));

        if (target.getRole() == UserRole.ADMIN && target.isActive() && userRepository.countActiveByRole(UserRole.ADMIN) <= 1) {
            throw new BusinessRuleException("LAST_ADMIN_PROTECTED", "Cannot delete the last active administrator");
        }
        refreshTokenRepository.revokeAllByUserId(targetUserId);
        userRepository.deleteById(targetUserId);
    }
}
