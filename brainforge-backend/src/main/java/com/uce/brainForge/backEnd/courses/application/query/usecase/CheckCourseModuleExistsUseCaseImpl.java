package com.uce.brainForge.backEnd.courses.application.query.usecase;

import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckCourseModuleExistsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseModuleReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class CheckCourseModuleExistsUseCaseImpl implements CheckCourseModuleExistsUseCase {

    private final CourseModuleReadPort courseModuleReadPort;

    public CheckCourseModuleExistsUseCaseImpl(CourseModuleReadPort courseModuleReadPort) {
        this.courseModuleReadPort = courseModuleReadPort;
    }

    @Override
    public boolean execute(UUID moduleId) {
        return moduleId != null && courseModuleReadPort.existsById(moduleId);
    }
}
