package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.dto.UpdateUserProfileCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.UpdateUserProfileUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.out.OrganizationReferencePort;
import com.uce.brainForge.backEnd.identity.domain.model.Gender;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateUserProfileUseCaseImpl implements UpdateUserProfileUseCase {

    private final UserRepository userRepository;
    private final OrganizationReferencePort organizationReferencePort;

    public UpdateUserProfileUseCaseImpl(UserRepository userRepository,
                                        OrganizationReferencePort organizationReferencePort) {
        this.userRepository = userRepository;
        this.organizationReferencePort = organizationReferencePort;
    }

    @Override
    @Transactional
    public User execute(UpdateUserProfileCommand command) {
        User user = userRepository.findById(command.userId())
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + command.userId()));

        IdentityCommandSupport.validateOrganizationRefs(command.institutionId(), command.departmentId(), organizationReferencePort);

        Gender gender = Gender.fromDbValue(command.gender());
        User updated = user.updateProfile(
                command.fullName(),
                command.institutionId(),
                command.departmentId(),
                command.fotoPerfil(),
                command.birthDate(),
                gender
        );
        return userRepository.save(updated);
    }
}
