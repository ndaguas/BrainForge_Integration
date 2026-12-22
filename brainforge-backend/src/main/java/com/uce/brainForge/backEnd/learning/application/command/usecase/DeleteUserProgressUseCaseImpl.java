package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeleteUserProgressUseCase;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteUserProgressUseCaseImpl implements DeleteUserProgressUseCase {

    private final UserProgressRepository userProgressRepository;

    public DeleteUserProgressUseCaseImpl(UserProgressRepository userProgressRepository) {
        this.userProgressRepository = userProgressRepository;
    }

    @Override
    @Transactional
    public void execute(UUID progressId) {
        if (!userProgressRepository.existsById(progressId)) {
            throw new ResourceNotFoundException("USER_PROGRESS_NOT_FOUND", "User progress not found: " + progressId);
        }
        userProgressRepository.deleteById(progressId);
    }
}
