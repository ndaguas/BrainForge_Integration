package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptReviewView;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ReviewActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class ReviewActivityAttemptUseCaseImpl implements ReviewActivityAttemptUseCase {

    private final LearningReadPort learningReadPort;

    public ReviewActivityAttemptUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public ActivityAttemptReviewView execute(UUID attemptId, AuthenticatedUser requester) {
        ActivityAttemptView attempt = learningReadPort.findActivityAttemptById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_ATTEMPT_NOT_FOUND",
                        "Activity attempt not found: " + attemptId));
        if (requester.isStudent()) {
            if (!attempt.studentId().equals(requester.userId())) {
                throw new ForbiddenException("ATTEMPT_FORBIDDEN", "Students can only review their own attempts");
            }
            if (!attempt.deliveryStatus().isTerminal()) {
                throw new BusinessRuleException("REVIEW_NOT_AVAILABLE",
                        "Activity result review is only available after submission");
            }
        }
        ActivityView activity = learningReadPort.findActivityById(attempt.activityId())
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND",
                        "Activity not found: " + attempt.activityId()));
        return new ActivityAttemptReviewView(attempt, activity.title(), activity.questions());
    }
}
