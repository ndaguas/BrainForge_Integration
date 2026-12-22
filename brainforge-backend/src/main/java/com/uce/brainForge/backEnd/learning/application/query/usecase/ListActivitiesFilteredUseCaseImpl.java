package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListActivitiesFilteredUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class ListActivitiesFilteredUseCaseImpl implements ListActivitiesFilteredUseCase {

    private final LearningReadPort learningReadPort;

    public ListActivitiesFilteredUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public PageResult<ActivityView> execute(UUID moduleId, UUID courseId, Boolean active, String query, PageQuery pageQuery) {
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        return learningReadPort.findActivitiesFiltered(moduleId, courseId, active, normalized, pageQuery);
    }
}
