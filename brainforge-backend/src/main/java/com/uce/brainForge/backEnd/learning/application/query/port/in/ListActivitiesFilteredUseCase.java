package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;

import java.util.UUID;

public interface ListActivitiesFilteredUseCase {
    PageResult<ActivityView> execute(UUID moduleId, UUID courseId, Boolean active, String query, PageQuery pageQuery);
}
