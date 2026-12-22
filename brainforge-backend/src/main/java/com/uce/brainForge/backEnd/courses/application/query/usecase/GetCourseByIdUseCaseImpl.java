package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseByIdUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetCourseByIdUseCaseImpl implements GetCourseByIdUseCase {

    private final CourseReadPort courseReadPort;

    public GetCourseByIdUseCaseImpl(CourseReadPort courseReadPort) {
        this.courseReadPort = courseReadPort;
    }

    @Override
    public CourseView execute(UUID courseId) {
        return CoursesQuerySupport.findCourseOrThrow(courseReadPort, courseId);
    }
}
