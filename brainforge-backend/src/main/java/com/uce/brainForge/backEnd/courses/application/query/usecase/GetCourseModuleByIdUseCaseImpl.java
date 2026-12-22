package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseModuleByIdUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseModuleReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetCourseModuleByIdUseCaseImpl implements GetCourseModuleByIdUseCase {

    private final CourseModuleReadPort courseModuleReadPort;

    public GetCourseModuleByIdUseCaseImpl(CourseModuleReadPort courseModuleReadPort) {
        this.courseModuleReadPort = courseModuleReadPort;
    }

    @Override
    public CourseModuleView execute(UUID moduleId) {
        return courseModuleReadPort.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_MODULE_NOT_FOUND", "Course module not found: " + moduleId));
    }
}
