package com.uce.brainForge.backEnd.evaluations.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptReviewView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ReviewEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Transactional(readOnly = true)
public class ReviewEvaluationAttemptUseCaseImpl implements ReviewEvaluationAttemptUseCase {

    private final EvaluationReadPort evaluationReadPort;

    public ReviewEvaluationAttemptUseCaseImpl(EvaluationReadPort evaluationReadPort) {
        this.evaluationReadPort = evaluationReadPort;
    }

    @Override
    public EvaluationAttemptReviewView execute(UUID attemptId, AuthenticatedUser requester) {
        EvaluationAttemptView attempt = evaluationReadPort.findAttemptById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_ATTEMPT_NOT_FOUND",
                        "Evaluation attempt not found: " + attemptId));

        if (requester.isStudent()) {
            if (!attempt.studentId().equals(requester.userId())) {
                throw new ForbiddenException("ATTEMPT_FORBIDDEN", "Students can only review their own attempts");
            }
            EvaluationView eval = EvaluationsQuerySupport.findEvaluationOrThrow(evaluationReadPort, attempt.evaluationId());
            if (eval.closingDate() != null && OffsetDateTime.now(ZoneOffset.UTC).isBefore(eval.closingDate())) {
                throw new ForbiddenException("REVIEW_NOT_YET_AVAILABLE",
                        "Detailed attempt review is only available after the evaluation closing date");
            }
        }
        var normalizedAnswers = evaluationReadPort.findAttemptAnswers(attemptId);
        return new EvaluationAttemptReviewView(attempt, normalizedAnswers);
    }
}
