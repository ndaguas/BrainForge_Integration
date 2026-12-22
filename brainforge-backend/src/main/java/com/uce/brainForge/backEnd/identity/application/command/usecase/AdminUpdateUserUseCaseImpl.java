package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.command.dto.AdminUpdateUserCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.AdminUpdateUserUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.out.OrganizationReferencePort;
import com.uce.brainForge.backEnd.identity.domain.model.Gender;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class AdminUpdateUserUseCaseImpl implements AdminUpdateUserUseCase {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final OrganizationReferencePort organizationReferencePort;

    public AdminUpdateUserUseCaseImpl(UserRepository userRepository,
                                      RefreshTokenRepository refreshTokenRepository,
                                      OrganizationReferencePort organizationReferencePort) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.organizationReferencePort = organizationReferencePort;
    }

    @Override
    @Transactional
    public User execute(AdminUpdateUserCommand command) {
        User target = userRepository.findById(command.targetUserId())
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + command.targetUserId()));

        IdentityCommandSupport.validateOrganizationRefs(
                command.institutionId(), command.departmentId(), organizationReferencePort);

        boolean demotingOrDeactivatingAdmin = target.getRole() == UserRole.ADMIN
                && target.isActive()
                && ((command.role() != null && command.role() != UserRole.ADMIN) || Boolean.FALSE.equals(command.active()));

        if (demotingOrDeactivatingAdmin && userRepository.countActiveByRole(UserRole.ADMIN) <= 1) {
            throw new BusinessRuleException("LAST_ADMIN_PROTECTED", "Cannot demote or deactivate the last active administrator");
        }

        Gender gender = Gender.fromDbValue(command.gender());
        User updated = target.updateProfile(
                command.fullName() != null ? command.fullName() : target.getFullName(),
                command.institutionId() != null ? command.institutionId() : target.getInstitutionId(),
                command.departmentId() != null ? command.departmentId() : target.getDepartmentId(),
                command.fotoPerfil() != null ? command.fotoPerfil() : target.getFotoPerfil(),
                command.birthDate() != null ? command.birthDate() : target.getBirthDate(),
                gender != null ? gender : target.getGender()
        );
        if (command.role() != null || command.active() != null) {
            updated = updated.updatePrivileges(command.role(), command.active());
        }

        User saved = userRepository.save(updated);
        if (!saved.isActive()) {
            refreshTokenRepository.revokeAllByUserId(saved.getId());
        }
        return saved;
    }
}
