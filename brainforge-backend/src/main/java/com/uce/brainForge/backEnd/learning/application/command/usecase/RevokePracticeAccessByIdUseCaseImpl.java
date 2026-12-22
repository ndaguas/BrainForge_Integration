package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.port.in.RevokePracticeAccessByIdUseCase;
import com.uce.brainForge.backEnd.learning.domain.model.PracticeAccess;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeAccessRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class RevokePracticeAccessByIdUseCaseImpl implements RevokePracticeAccessByIdUseCase {

    private final PracticeAccessRepository practiceAccessRepository;

    public RevokePracticeAccessByIdUseCaseImpl(PracticeAccessRepository practiceAccessRepository) {
        this.practiceAccessRepository = practiceAccessRepository;
    }

    @Override
    @Transactional
    public void execute(UUID accessId, UUID actorUserId) {
        PracticeAccess existing = practiceAccessRepository.findById(accessId)
                .orElseThrow(() -> new ResourceNotFoundException("PRACTICE_ACCESS_NOT_FOUND",
                        "Practice access not found: " + accessId));
        practiceAccessRepository.save(existing.revoke(actorUserId, null));
    }
}
