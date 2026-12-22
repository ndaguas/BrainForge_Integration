package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckStudentCourseAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class CheckStudentCourseAccessUseCaseImpl implements CheckStudentCourseAccessUseCase {

    private final CourseReadPort courseReadPort;

    public CheckStudentCourseAccessUseCaseImpl(CourseReadPort courseReadPort) {
        this.courseReadPort = courseReadPort;
    }

    @Override
    public boolean execute(UUID courseId, UUID studentId) {
        return courseReadPort.hasActiveStudentAccess(courseId, studentId);
    }
}
