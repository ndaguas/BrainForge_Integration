package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListFilteredActivityAttemptsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListFilteredActivityAttemptsUseCaseImpl implements ListFilteredActivityAttemptsUseCase {

    private final LearningReadPort learningReadPort;

    public ListFilteredActivityAttemptsUseCaseImpl(LearningReadPort learningReadPort) {
        this.learningReadPort = learningReadPort;
    }

    @Override
    public PageResult<ActivityAttemptView> execute(UUID activityId, UUID courseId, UUID studentId, String status, PageQuery pageQuery) {
        String normalizedStatus = (status != null && !status.isBlank()) ? status.trim().toLowerCase(Locale.ROOT) : null;
        return learningReadPort.findAttemptsFiltered(activityId, courseId, studentId, normalizedStatus, pageQuery);
    }
}
