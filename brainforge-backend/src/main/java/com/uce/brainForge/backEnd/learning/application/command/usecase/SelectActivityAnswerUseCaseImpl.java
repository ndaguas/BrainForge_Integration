package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SelectActivityAnswerUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class SelectActivityAnswerUseCaseImpl implements SelectActivityAnswerUseCase {

    private final ActivityAttemptRepository attemptRepository;
    private final ActivityRepository activityRepository;
    private final LearningExternalReferencePort externalRefPort;

    public SelectActivityAnswerUseCaseImpl(ActivityAttemptRepository attemptRepository,
                                           ActivityRepository activityRepository,
                                           LearningExternalReferencePort externalRefPort) {
        this.attemptRepository = attemptRepository;
        this.activityRepository = activityRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public ActivityAttempt execute(UUID attemptId, UUID studentId, String questionKey, Object answer) {
        ActivityAttempt attempt = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_ATTEMPT_NOT_FOUND",
                        "Activity attempt not found: " + attemptId));
        if (!attempt.getStudentId().equals(studentId)) {
            throw new ForbiddenException("ATTEMPT_FORBIDDEN", "You can only save answers on your own attempt");
        }
        LearningCommandSupport.validateStudentCanAttempt(
                activityRepository, externalRefPort, attempt.getActivityId(), studentId);
        // Saves answer without grading; grading is performed only after final submission.
        return attemptRepository.save(attempt.selectAnswer(questionKey, answer));
    }
}
