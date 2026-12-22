package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStatisticsView;

import java.util.UUID;

public interface GetCourseStatisticsUseCase {
    CourseStatisticsView execute(UUID courseId, AuthenticatedUser requester);
}
