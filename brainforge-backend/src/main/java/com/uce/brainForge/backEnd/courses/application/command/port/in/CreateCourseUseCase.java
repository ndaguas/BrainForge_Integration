package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.courses.application.command.dto.CreateCourseCommand;
import com.uce.brainForge.backEnd.courses.domain.model.Course;

public interface CreateCourseUseCase {
    Course execute(CreateCourseCommand command);
}
