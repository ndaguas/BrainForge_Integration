package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.CoursePerformanceView;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.List;
import java.util.UUID;

public interface ListCoursePerformanceUseCase {
    List<CoursePerformanceView> execute(UUID academicPeriodId, AuthenticatedUser requester);
}
