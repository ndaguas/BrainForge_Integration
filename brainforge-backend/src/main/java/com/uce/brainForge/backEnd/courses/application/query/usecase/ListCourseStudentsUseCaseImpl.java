package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStudentView;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCourseStudentsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class ListCourseStudentsUseCaseImpl implements ListCourseStudentsUseCase {

    private final CourseReadPort courseReadPort;

    public ListCourseStudentsUseCaseImpl(CourseReadPort courseReadPort) {
        this.courseReadPort = courseReadPort;
    }

    @Override
    public PageResult<CourseStudentView> execute(UUID courseId, AuthenticatedUser requester, PageQuery pageQuery) {
        CourseView course = CoursesQuerySupport.findCourseOrThrow(courseReadPort, courseId);
        CoursesQuerySupport.ensureCanManage(course, requester);
        return courseReadPort.findEnrolledStudents(courseId, pageQuery);
    }
}
