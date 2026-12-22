package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.courses.application.command.dto.CreateCourseModuleCommand;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;

public interface CreateCourseModuleUseCase {
    CourseModule execute(CreateCourseModuleCommand command);
}
