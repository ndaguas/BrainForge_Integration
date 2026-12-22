package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.courses.application.command.dto.UpdateCourseCommand;
import com.uce.brainForge.backEnd.courses.domain.model.Course;

public interface UpdateCourseUseCase {
    Course execute(UpdateCourseCommand command);
}
