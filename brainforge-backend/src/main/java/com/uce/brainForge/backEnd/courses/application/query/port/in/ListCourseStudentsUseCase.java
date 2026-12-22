package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStudentView;

import java.util.UUID;

public interface ListCourseStudentsUseCase {
    PageResult<CourseStudentView> execute(UUID courseId, AuthenticatedUser requester, PageQuery pageQuery);
}
