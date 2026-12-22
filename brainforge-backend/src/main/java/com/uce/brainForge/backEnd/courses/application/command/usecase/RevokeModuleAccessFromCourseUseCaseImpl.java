package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.courses.application.command.dto.SetModuleAccessCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.RevokeModuleAccessFromCourseUseCase;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.ModuleAccessRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class RevokeModuleAccessFromCourseUseCaseImpl implements RevokeModuleAccessFromCourseUseCase {

    private final ModuleAccessRepository moduleAccessRepository;
    private final CourseModuleRepository courseModuleRepository;
    private final CourseRepository courseRepository;
    private final CourseStudentRepository courseStudentRepository;

    public RevokeModuleAccessFromCourseUseCaseImpl(ModuleAccessRepository moduleAccessRepository,
                                                   CourseModuleRepository courseModuleRepository,
                                                   CourseRepository courseRepository,
                                                   CourseStudentRepository courseStudentRepository) {
        this.moduleAccessRepository = moduleAccessRepository;
        this.courseModuleRepository = courseModuleRepository;
        this.courseRepository = courseRepository;
        this.courseStudentRepository = courseStudentRepository;
    }

    @Override
    @Transactional
    public List<ModuleAccess> execute(SetModuleAccessCommand command) {
        return CoursesCommandSupport.updateBulkModuleAccess(
                command, false, moduleAccessRepository, courseModuleRepository, courseRepository, courseStudentRepository
        );
    }
}
