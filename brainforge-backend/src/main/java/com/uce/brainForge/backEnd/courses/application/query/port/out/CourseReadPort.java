package com.uce.brainForge.backEnd.courses.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStatisticsView;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStudentView;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;

import java.util.Optional;
import java.util.UUID;

public interface CourseReadPort {
    Optional<CourseView> findById(UUID id);

    Optional<CourseView> findByCode(String code);

    PageResult<CourseView> findFiltered(String query,
                                        UUID academicPeriodId,
                                        UUID professorId,
                                        UUID institutionId,
                                        Boolean active,
                                        PageQuery pageQuery);

    PageResult<CourseView> findByStudentId(UUID studentId, PageQuery pageQuery);

    PageResult<CourseView> findByManagerId(UUID userId, PageQuery pageQuery);

    PageResult<CourseStudentView> findEnrolledStudents(UUID courseId, PageQuery pageQuery);

    boolean hasActiveStudentAccess(UUID courseId, UUID studentId);

    CourseStatisticsView getCourseStatistics(UUID courseId);
}
