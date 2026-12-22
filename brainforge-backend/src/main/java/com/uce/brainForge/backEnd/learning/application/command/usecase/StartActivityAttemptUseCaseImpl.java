package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.learning.application.command.port.in.StartActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class StartActivityAttemptUseCaseImpl implements StartActivityAttemptUseCase {

    private final ActivityRepository activityRepository;
    private final ActivityAttemptRepository activityAttemptRepository;
    private final UserProgressRepository userProgressRepository;
    private final LearningExternalReferencePort externalRefPort;

    public StartActivityAttemptUseCaseImpl(ActivityRepository activityRepository,
                                           ActivityAttemptRepository activityAttemptRepository,
                                           UserProgressRepository userProgressRepository,
                                           LearningExternalReferencePort externalRefPort) {
        this.activityRepository = activityRepository;
        this.activityAttemptRepository = activityAttemptRepository;
        this.userProgressRepository = userProgressRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public ActivityAttempt execute(UUID activityId, UUID studentId) {
        Activity activity = LearningCommandSupport.validateStudentCanAttempt(
                activityRepository, externalRefPort, activityId, studentId);

        var existingPending = activityAttemptRepository.findPendingByActivityIdAndStudentId(activityId, studentId);
        if (existingPending.isPresent()) {
            return existingPending.get();
        }

        LearningCommandSupport.ensureWithinMaxAttempts(activityAttemptRepository, activity, studentId);
        int nextAttemptNumber = activityAttemptRepository.findMaxAttemptNumber(activityId, studentId) + 1;
        ActivityAttempt attempt = ActivityAttempt.startPending(
                activityId, studentId, nextAttemptNumber, activity.getMaxAttempts()
        );
        ActivityAttempt saved = activityAttemptRepository.save(attempt);
        LearningCommandSupport.markProgressInProgress(userProgressRepository, studentId, activityId);
        return saved;
    }
}
