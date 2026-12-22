package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;

import java.util.UUID;

public interface ListAllCourseModulesUseCase {
    PageResult<CourseModuleView> execute(UUID courseId, Boolean active, String query, PageQuery pageQuery);
}
