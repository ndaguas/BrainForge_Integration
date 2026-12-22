package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.dto.SetPracticeAccessCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SetStudentPracticeAccessUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.domain.model.PracticeAccess;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeAccessRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeRepository;
import org.springframework.transaction.annotation.Transactional;

public class SetStudentPracticeAccessUseCaseImpl implements SetStudentPracticeAccessUseCase {

    private final PracticeRepository practiceRepository;
    private final PracticeAccessRepository practiceAccessRepository;
    private final LearningExternalReferencePort externalRefPort;

    public SetStudentPracticeAccessUseCaseImpl(PracticeRepository practiceRepository,
                                               PracticeAccessRepository practiceAccessRepository,
                                               LearningExternalReferencePort externalRefPort) {
        this.practiceRepository = practiceRepository;
        this.practiceAccessRepository = practiceAccessRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public PracticeAccess execute(SetPracticeAccessCommand command) {
        if (!practiceRepository.existsById(command.practiceId())) {
            throw new ResourceNotFoundException("PRACTICE_NOT_FOUND", "Practice not found: " + command.practiceId());
        }
        if (!externalRefPort.userExists(command.studentId())) {
            throw new ResourceNotFoundException("USER_NOT_FOUND", "Student not found: " + command.studentId());
        }
        PracticeAccess updated = practiceAccessRepository
                .findByPracticeIdAndStudentId(command.practiceId(), command.studentId())
                .map(existing -> command.enabled()
                        ? existing.grant(command.actorUserId(), command.expiresAt(), command.notes())
                        : existing.revoke(command.actorUserId(), command.notes()))
                .orElseGet(() -> command.enabled()
                        ? PracticeAccess.createGranted(command.practiceId(), command.studentId(),
                                command.actorUserId(), command.expiresAt(), command.notes())
                        : PracticeAccess.createRevoked(command.practiceId(), command.studentId(),
                                command.actorUserId(), command.notes()));
        return practiceAccessRepository.save(updated);
    }
}
