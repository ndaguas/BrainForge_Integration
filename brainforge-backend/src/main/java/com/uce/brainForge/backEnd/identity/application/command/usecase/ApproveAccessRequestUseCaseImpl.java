package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.dto.DecideAccessRequestCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ApproveAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.AccessRequestRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class ApproveAccessRequestUseCaseImpl implements ApproveAccessRequestUseCase {

    private final AccessRequestRepository accessRequestRepository;
    private final UserRepository userRepository;

    public ApproveAccessRequestUseCaseImpl(AccessRequestRepository accessRequestRepository,
                                           UserRepository userRepository) {
        this.accessRequestRepository = accessRequestRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public AccessRequest execute(DecideAccessRequestCommand command) {
        AccessRequest existing = accessRequestRepository.findById(command.requestId())
                .orElseThrow(() -> new ResourceNotFoundException("ACCESS_REQUEST_NOT_FOUND",
                        "Access request not found: " + command.requestId()));

        AccessRequest approved = accessRequestRepository.save(
                existing.approve(command.decidedByUserId(), command.decisionNote())
        );

        User applicant = userRepository.findById(existing.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + existing.getUserId()));

        User updatedUser = applicant.assignOrganization(existing.getInstitutionId(), existing.getDepartmentId());
        if (command.assignRole() != null) {
            updatedUser = updatedUser.updatePrivileges(command.assignRole(), null);
        }
        userRepository.save(updatedUser);
        return approved;
    }
}
