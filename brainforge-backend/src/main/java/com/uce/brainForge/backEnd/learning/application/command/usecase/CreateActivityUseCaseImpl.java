package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.dto.CreateActivityCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.CreateActivityUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreateActivityUseCaseImpl implements CreateActivityUseCase {

    private final ActivityRepository activityRepository;
    private final LearningExternalReferencePort externalRefPort;

    public CreateActivityUseCaseImpl(ActivityRepository activityRepository,
                                     LearningExternalReferencePort externalRefPort) {
        this.activityRepository = activityRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public Activity execute(CreateActivityCommand command) {
        if (!externalRefPort.moduleExists(command.moduleId())) {
            throw new ResourceNotFoundException("COURSE_MODULE_NOT_FOUND", "Course module not found: " + command.moduleId());
        }
        Activity candidate = Activity.createNew(
                command.moduleId(), command.title(), command.instructions(), command.questions(),
                command.orderIndex(), command.durationMinutes(), command.closingDate(), command.maxAttempts()
        );
        activityRepository.findByModuleIdAndOrderIndex(candidate.getModuleId(), candidate.getOrderIndex())
                .ifPresent(existing -> {
                    throw new ResourceConflictException("ACTIVITY_ORDER_EXISTS",
                            "An activity with orderIndex " + candidate.getOrderIndex() + " already exists in this module");
                });
        return activityRepository.save(candidate);
    }
}
