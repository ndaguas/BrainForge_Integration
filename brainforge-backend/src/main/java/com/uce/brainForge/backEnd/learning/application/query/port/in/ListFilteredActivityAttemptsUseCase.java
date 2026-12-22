package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;

import java.util.UUID;

public interface ListFilteredActivityAttemptsUseCase {
    PageResult<ActivityAttemptView> execute(UUID activityId, UUID courseId, UUID studentId, String status, PageQuery pageQuery);
}
