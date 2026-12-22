package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.courses.application.command.dto.UpdateCourseModuleCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.UpdateCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateCourseModuleUseCaseImpl implements UpdateCourseModuleUseCase {

    private final CourseModuleRepository courseModuleRepository;
    private final CourseRepository courseRepository;

    public UpdateCourseModuleUseCaseImpl(CourseModuleRepository courseModuleRepository,
                                         CourseRepository courseRepository) {
        this.courseModuleRepository = courseModuleRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public CourseModule execute(UpdateCourseModuleCommand command) {
        CourseModule existing = courseModuleRepository.findById(command.moduleId())
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_MODULE_NOT_FOUND", "Course module not found: " + command.moduleId()));
        Course course = CoursesCommandSupport.findCourseOrThrow(courseRepository, existing.getCourseId());
        CoursesCommandSupport.ensureCanManage(course, command.requester());

        CourseModule updated = existing.updateDetails(
                command.moduleKey(), command.title(), command.description(),
                command.orderIndex(), command.disponibilidadTecnica(), command.active()
        );
        CoursesCommandSupport.validateModuleUniqueness(courseModuleRepository, updated, existing.getId());
        return courseModuleRepository.save(updated);
    }
}
