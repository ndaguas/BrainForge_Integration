package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.command.dto.UpdateUserPrivilegesCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.UpdateUserPrivilegesUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateUserPrivilegesUseCaseImpl implements UpdateUserPrivilegesUseCase {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;

    public UpdateUserPrivilegesUseCaseImpl(UserRepository userRepository,
                                           RefreshTokenRepository refreshTokenRepository) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    @Transactional
    public User execute(UpdateUserPrivilegesCommand command) {
        User target = userRepository.findById(command.targetUserId())
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + command.targetUserId()));

        boolean demotingOrDeactivatingAdmin = target.getRole() == UserRole.ADMIN
                && target.isActive()
                && ((command.role() != null && command.role() != UserRole.ADMIN) || Boolean.FALSE.equals(command.active()));

        if (demotingOrDeactivatingAdmin && userRepository.countActiveByRole(UserRole.ADMIN) <= 1) {
            throw new BusinessRuleException("LAST_ADMIN_PROTECTED", "Cannot demote or deactivate the last active administrator");
        }

        User updated = userRepository.save(target.updatePrivileges(command.role(), command.active()));
        if (!updated.isActive()) {
            refreshTokenRepository.revokeAllByUserId(updated.getId());
        }
        return updated;
    }
}
