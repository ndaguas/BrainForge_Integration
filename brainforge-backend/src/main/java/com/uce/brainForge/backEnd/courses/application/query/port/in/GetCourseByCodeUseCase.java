package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;

public interface GetCourseByCodeUseCase {
    CourseView execute(String code);
}
