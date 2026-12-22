package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.application.command.port.in.DeleteCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteCourseModuleUseCaseImpl implements DeleteCourseModuleUseCase {

    private final CourseModuleRepository courseModuleRepository;
    private final CourseRepository courseRepository;

    public DeleteCourseModuleUseCaseImpl(CourseModuleRepository courseModuleRepository,
                                         CourseRepository courseRepository) {
        this.courseModuleRepository = courseModuleRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public void execute(UUID moduleId, AuthenticatedUser requester) {
        CourseModule existing = courseModuleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_MODULE_NOT_FOUND", "Course module not found: " + moduleId));
        Course course = CoursesCommandSupport.findCourseOrThrow(courseRepository, existing.getCourseId());
        CoursesCommandSupport.ensureCanManage(course, requester);
        courseModuleRepository.deleteById(moduleId);
    }
}
