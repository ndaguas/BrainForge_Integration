package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeleteActivityUseCase;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteActivityUseCaseImpl implements DeleteActivityUseCase {

    private final ActivityRepository activityRepository;

    public DeleteActivityUseCaseImpl(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    @Override
    @Transactional
    public void execute(UUID activityId) {
        if (!activityRepository.existsById(activityId)) {
            throw new ResourceNotFoundException("ACTIVITY_NOT_FOUND", "Activity not found: " + activityId);
        }
        activityRepository.deleteById(activityId);
    }
}
