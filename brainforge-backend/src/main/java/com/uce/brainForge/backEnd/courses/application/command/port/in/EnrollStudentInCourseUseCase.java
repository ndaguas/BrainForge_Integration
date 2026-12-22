package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;

import java.util.UUID;

public interface EnrollStudentInCourseUseCase {
    CourseStudent execute(UUID courseId, UUID studentId, AuthenticatedUser requester);
}
