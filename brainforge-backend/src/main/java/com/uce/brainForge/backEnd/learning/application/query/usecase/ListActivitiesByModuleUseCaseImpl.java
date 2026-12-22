package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivitiesByModuleUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListActivitiesByModuleUseCaseImpl implements ListActivitiesByModuleUseCase {

    private final LearningReadPort learningReadPort;

    public ListActivitiesByModuleUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public List<ActivityView> execute(UUID moduleId) {
        return learningReadPort.findActivitiesByModuleId(moduleId);
    }
}
