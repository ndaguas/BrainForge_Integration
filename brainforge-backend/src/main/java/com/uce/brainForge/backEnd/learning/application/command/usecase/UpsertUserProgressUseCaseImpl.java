package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.dto.UpsertUserProgressCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpsertUserProgressUseCase;
import com.uce.brainForge.backEnd.learning.domain.model.ProgressStatus;
import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpsertUserProgressUseCaseImpl implements UpsertUserProgressUseCase {

    private final UserProgressRepository userProgressRepository;
    private final ActivityRepository activityRepository;

    public UpsertUserProgressUseCaseImpl(UserProgressRepository userProgressRepository,
                                         ActivityRepository activityRepository) {
        this.userProgressRepository = userProgressRepository;
        this.activityRepository = activityRepository;
    }

    @Override
    @Transactional
    public UserProgress execute(UpsertUserProgressCommand command) {
        if (!activityRepository.existsById(command.activityId())) {
            throw new ResourceNotFoundException("ACTIVITY_NOT_FOUND", "Activity not found: " + command.activityId());
        }
        ProgressStatus parsedStatus = (command.status() != null && !command.status().isBlank())
                ? ProgressStatus.fromDbValue(command.status())
                : null;
        UserProgress progress = userProgressRepository
                .findByStudentIdAndActivityId(command.studentId(), command.activityId())
                .map(existing -> existing.updateProgress(command.progressPct(), parsedStatus))
                .orElseGet(() -> UserProgress.createNew(
                        command.studentId(), command.activityId(), command.progressPct(), parsedStatus));
        return userProgressRepository.save(progress);
    }
}
