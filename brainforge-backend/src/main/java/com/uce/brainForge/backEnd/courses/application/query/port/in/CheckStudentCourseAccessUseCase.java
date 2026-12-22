package com.uce.brainForge.backEnd.courses.application.query.port.in;

import java.util.UUID;

public interface CheckStudentCourseAccessUseCase {
    boolean execute(UUID courseId, UUID studentId);
}
