package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.dto.DecideAccessRequestCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RejectAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;
import com.uce.brainForge.backEnd.identity.domain.repository.AccessRequestRepository;
import org.springframework.transaction.annotation.Transactional;

public class RejectAccessRequestUseCaseImpl implements RejectAccessRequestUseCase {

    private final AccessRequestRepository accessRequestRepository;

    public RejectAccessRequestUseCaseImpl(AccessRequestRepository accessRequestRepository) {
        this.accessRequestRepository = accessRequestRepository;
    }

    @Override
    @Transactional
    public AccessRequest execute(DecideAccessRequestCommand command) {
        AccessRequest existing = accessRequestRepository.findById(command.requestId())
                .orElseThrow(() -> new ResourceNotFoundException("ACCESS_REQUEST_NOT_FOUND",
                        "Access request not found: " + command.requestId()));

        return accessRequestRepository.save(existing.reject(command.decidedByUserId(), command.decisionNote()));
    }
}
