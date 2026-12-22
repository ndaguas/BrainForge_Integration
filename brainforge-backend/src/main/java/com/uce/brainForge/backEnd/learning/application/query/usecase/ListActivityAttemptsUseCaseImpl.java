package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListActivityAttemptsUseCaseImpl implements ListActivityAttemptsUseCase {

    private final LearningReadPort learningReadPort;

    public ListActivityAttemptsUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public List<ActivityAttemptView> execute(UUID activityId) {
        return learningReadPort.findAttemptsByActivityId(activityId);
    }
}
