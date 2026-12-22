package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentAcademicInfoView;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.List;
import java.util.UUID;

public interface ListCourseStudentsAcademicInfoUseCase {
    List<StudentAcademicInfoView> execute(UUID courseId, String query, Boolean accessEnabled, AuthenticatedUser requester);
}
