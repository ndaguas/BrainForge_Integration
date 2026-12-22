package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.application.command.port.in.DeleteCourseUseCase;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteCourseUseCaseImpl implements DeleteCourseUseCase {

    private final CourseRepository courseRepository;

    public DeleteCourseUseCaseImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    @Transactional
    public void execute(UUID courseId, AuthenticatedUser requester) {
        Course existing = CoursesCommandSupport.findCourseOrThrow(courseRepository, courseId);
        CoursesCommandSupport.ensureCanManage(existing, requester);
        courseRepository.deleteById(courseId);
    }
}
