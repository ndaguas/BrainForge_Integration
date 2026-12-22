package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.application.command.port.in.RemoveStudentFromCourseUseCase;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class RemoveStudentFromCourseUseCaseImpl implements RemoveStudentFromCourseUseCase {

    private final CourseRepository courseRepository;
    private final CourseStudentRepository courseStudentRepository;

    public RemoveStudentFromCourseUseCaseImpl(CourseRepository courseRepository,
                                              CourseStudentRepository courseStudentRepository) {
        this.courseRepository = courseRepository;
        this.courseStudentRepository = courseStudentRepository;
    }

    @Override
    @Transactional
    public void execute(UUID courseId, UUID studentId, AuthenticatedUser requester) {
        Course course = CoursesCommandSupport.findCourseOrThrow(courseRepository, courseId);
        CoursesCommandSupport.ensureCanManage(course, requester);
        if (!courseStudentRepository.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw new ResourceNotFoundException("ENROLLMENT_NOT_FOUND", "Student is not enrolled in this course");
        }
        courseStudentRepository.deleteByCourseIdAndStudentId(courseId, studentId);
    }
}
