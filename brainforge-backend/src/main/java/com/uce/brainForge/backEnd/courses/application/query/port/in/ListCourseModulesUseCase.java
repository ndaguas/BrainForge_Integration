package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;

import java.util.List;
import java.util.UUID;

public interface ListCourseModulesUseCase {
    List<CourseModuleView> execute(UUID courseId);
}
