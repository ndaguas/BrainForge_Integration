package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.learning.application.query.dto.UserProgressView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivityProgressUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListActivityProgressUseCaseImpl implements ListActivityProgressUseCase {

    private final LearningReadPort learningReadPort;

    public ListActivityProgressUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public List<UserProgressView> execute(UUID activityId) {
        return learningReadPort.findProgressByActivityId(activityId);
    }
}
