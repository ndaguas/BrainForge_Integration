package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;

import java.util.UUID;

public interface GetCourseModuleByIdUseCase {
    CourseModuleView execute(UUID moduleId);
}
