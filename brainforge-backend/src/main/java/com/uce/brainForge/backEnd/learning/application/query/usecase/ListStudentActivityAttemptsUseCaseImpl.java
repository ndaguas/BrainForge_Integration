package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListStudentActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListStudentActivityAttemptsUseCaseImpl implements ListStudentActivityAttemptsUseCase {

    private final LearningReadPort learningReadPort;

    public ListStudentActivityAttemptsUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public List<ActivityAttemptView> execute(UUID activityId, UUID studentId, AuthenticatedUser requester) {
        if (requester.isStudent() && !requester.userId().equals(studentId)) {
            throw new ForbiddenException("ATTEMPT_FORBIDDEN", "Students can only view their own activity attempts");
        }
        return learningReadPort.findAttemptsByActivityIdAndStudentId(activityId, studentId);
    }
}
