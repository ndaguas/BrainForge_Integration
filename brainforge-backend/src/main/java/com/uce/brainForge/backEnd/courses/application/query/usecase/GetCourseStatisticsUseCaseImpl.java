package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStatisticsView;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseStatisticsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetCourseStatisticsUseCaseImpl implements GetCourseStatisticsUseCase {

    private final CourseReadPort courseReadPort;

    public GetCourseStatisticsUseCaseImpl(CourseReadPort courseReadPort) {
        this.courseReadPort = courseReadPort;
    }

    @Override
    public CourseStatisticsView execute(UUID courseId, AuthenticatedUser requester) {
        CourseView course = CoursesQuerySupport.findCourseOrThrow(courseReadPort, courseId);
        CoursesQuerySupport.ensureCanManage(course, requester);
        return courseReadPort.getCourseStatistics(courseId);
    }
}
