package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetActivityAttemptByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetActivityAttemptByIdUseCaseImpl implements GetActivityAttemptByIdUseCase {

    private final LearningReadPort learningReadPort;

    public GetActivityAttemptByIdUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public ActivityAttemptView execute(UUID attemptId, AuthenticatedUser requester) {
        ActivityAttemptView attempt = learningReadPort.findActivityAttemptById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_ATTEMPT_NOT_FOUND",
                        "Activity attempt not found: " + attemptId));
        if (requester.isStudent() && !attempt.studentId().equals(requester.userId())) {
            throw new ForbiddenException("ATTEMPT_FORBIDDEN", "You can only view your own attempts");
        }
        return attempt;
    }
}
