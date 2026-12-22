package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetActivityByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetActivityByIdUseCaseImpl implements GetActivityByIdUseCase {

    private final LearningReadPort learningReadPort;

    public GetActivityByIdUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public ActivityView execute(UUID id) {
        return learningReadPort.findActivityById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND", "Activity not found: " + id));
    }
}
