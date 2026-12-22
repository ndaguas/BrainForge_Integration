package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.dto.SubmitAccessRequestCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.SubmitAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.command.port.out.OrganizationReferencePort;
import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;
import com.uce.brainForge.backEnd.identity.domain.repository.AccessRequestRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class SubmitAccessRequestUseCaseImpl implements SubmitAccessRequestUseCase {

    private final AccessRequestRepository accessRequestRepository;
    private final UserRepository userRepository;
    private final OrganizationReferencePort organizationReferencePort;

    public SubmitAccessRequestUseCaseImpl(AccessRequestRepository accessRequestRepository,
                                          UserRepository userRepository,
                                          OrganizationReferencePort organizationReferencePort) {
        this.accessRequestRepository = accessRequestRepository;
        this.userRepository = userRepository;
        this.organizationReferencePort = organizationReferencePort;
    }

    @Override
    @Transactional
    public AccessRequest execute(SubmitAccessRequestCommand command) {
        if (!userRepository.existsById(command.userId())) {
            throw new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + command.userId());
        }
        if (!organizationReferencePort.institutionExists(command.institutionId())) {
            throw new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + command.institutionId());
        }
        if (command.departmentId() != null && !organizationReferencePort.departmentExists(command.departmentId())) {
            throw new ResourceNotFoundException("DEPARTMENT_NOT_FOUND", "Department not found: " + command.departmentId());
        }
        accessRequestRepository.findByUserId(command.userId()).ifPresent(existing -> {
            throw new ResourceConflictException("ACCESS_REQUEST_ALREADY_EXISTS",
                    "User already has an access request with status: " + existing.getStatus().toDbValue());
        });

        AccessRequest request = AccessRequest.submit(
                command.userId(), command.institutionId(), command.departmentId(), command.termsAccepted()
        );
        return accessRequestRepository.save(request);
    }
}
