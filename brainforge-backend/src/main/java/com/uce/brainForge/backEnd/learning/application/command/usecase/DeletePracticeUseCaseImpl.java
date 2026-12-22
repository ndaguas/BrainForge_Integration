package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeletePracticeUseCase;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeletePracticeUseCaseImpl implements DeletePracticeUseCase {

    private final PracticeRepository practiceRepository;

    public DeletePracticeUseCaseImpl(PracticeRepository practiceRepository) {
        this.practiceRepository = practiceRepository;
    }

    @Override
    @Transactional
    public void execute(UUID practiceId) {
        if (!practiceRepository.existsById(practiceId)) {
            throw new ResourceNotFoundException("PRACTICE_NOT_FOUND", "Practice not found: " + practiceId);
        }
        practiceRepository.deleteById(practiceId);
    }
}
