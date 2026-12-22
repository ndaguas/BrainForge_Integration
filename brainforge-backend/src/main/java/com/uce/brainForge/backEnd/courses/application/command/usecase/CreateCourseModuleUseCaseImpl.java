package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.courses.application.command.dto.CreateCourseModuleCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.CreateCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreateCourseModuleUseCaseImpl implements CreateCourseModuleUseCase {

    private final CourseModuleRepository courseModuleRepository;
    private final CourseRepository courseRepository;

    public CreateCourseModuleUseCaseImpl(CourseModuleRepository courseModuleRepository,
                                         CourseRepository courseRepository) {
        this.courseModuleRepository = courseModuleRepository;
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public CourseModule execute(CreateCourseModuleCommand command) {
        Course course = CoursesCommandSupport.findCourseOrThrow(courseRepository, command.courseId());
        CoursesCommandSupport.ensureCanManage(course, command.requester());

        CourseModule candidate = CourseModule.createNew(
                command.courseId(), command.moduleKey(), command.title(),
                command.description(), command.orderIndex(), command.disponibilidadTecnica()
        );
        CoursesCommandSupport.validateModuleUniqueness(courseModuleRepository, candidate, null);
        return courseModuleRepository.save(candidate);
    }
}
