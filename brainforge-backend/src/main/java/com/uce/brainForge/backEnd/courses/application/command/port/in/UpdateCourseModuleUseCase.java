package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.courses.application.command.dto.UpdateCourseModuleCommand;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;

public interface UpdateCourseModuleUseCase {
    CourseModule execute(UpdateCourseModuleCommand command);
}
