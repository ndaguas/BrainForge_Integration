package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;

import java.util.UUID;

public interface SetCourseStudentAccessUseCase {
    CourseStudent execute(UUID courseId, UUID studentId, boolean accessEnabled, AuthenticatedUser requester);
}
