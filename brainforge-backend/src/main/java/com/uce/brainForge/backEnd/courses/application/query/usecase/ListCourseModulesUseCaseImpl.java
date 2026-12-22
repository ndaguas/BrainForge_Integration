package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCourseModulesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseModuleReadPort;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListCourseModulesUseCaseImpl implements ListCourseModulesUseCase {

    private final CourseReadPort courseReadPort;
    private final CourseModuleReadPort courseModuleReadPort;

    public ListCourseModulesUseCaseImpl(CourseReadPort courseReadPort,
                                        CourseModuleReadPort courseModuleReadPort) {
        this.courseReadPort = courseReadPort;
        this.courseModuleReadPort = courseModuleReadPort;
    }

    @Override
    public List<CourseModuleView> execute(UUID courseId) {
        CoursesQuerySupport.findCourseOrThrow(courseReadPort, courseId);
        return courseModuleReadPort.findByCourseIdOrderByOrderIndex(courseId);
    }
}
