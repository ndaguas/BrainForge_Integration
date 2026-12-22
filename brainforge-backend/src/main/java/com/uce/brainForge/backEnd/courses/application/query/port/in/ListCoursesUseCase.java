package com.uce.brainForge.backEnd.courses.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;

import java.util.UUID;

public interface ListCoursesUseCase {
    PageResult<CourseView> execute(String query,
                                   UUID academicPeriodId,
                                   UUID professorId,
                                   UUID institutionId,
                                   Boolean active,
                                   PageQuery pageQuery);
}
