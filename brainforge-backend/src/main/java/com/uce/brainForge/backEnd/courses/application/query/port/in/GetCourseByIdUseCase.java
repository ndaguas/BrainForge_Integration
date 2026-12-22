package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;

import java.util.UUID;

public interface GetCourseByIdUseCase {
    CourseView execute(UUID courseId);
}
