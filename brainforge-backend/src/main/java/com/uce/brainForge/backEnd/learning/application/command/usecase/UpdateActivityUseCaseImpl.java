package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.dto.UpdateActivityCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpdateActivityUseCase;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateActivityUseCaseImpl implements UpdateActivityUseCase {

    private final ActivityRepository activityRepository;

    public UpdateActivityUseCaseImpl(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    @Override
    @Transactional
    public Activity execute(UpdateActivityCommand command) {
        Activity existing = activityRepository.findById(command.activityId())
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND", "Activity not found: " + command.activityId()));
        Activity updated = existing.updateDetails(
                command.title(), command.instructions(), command.questions(), command.orderIndex(),
                command.durationMinutes(), command.closingDate(), command.maxAttempts(), command.active()
        );
        activityRepository.findByModuleIdAndOrderIndex(updated.getModuleId(), updated.getOrderIndex())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ResourceConflictException("ACTIVITY_ORDER_EXISTS",
                            "An activity with orderIndex " + updated.getOrderIndex() + " already exists in this module");
                });
        return activityRepository.save(updated);
    }
}
