package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.CourseAcademicInfoView;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.UUID;

public interface GetCourseAcademicInformationUseCase {
    CourseAcademicInfoView execute(UUID courseId, AuthenticatedUser requester);
}
