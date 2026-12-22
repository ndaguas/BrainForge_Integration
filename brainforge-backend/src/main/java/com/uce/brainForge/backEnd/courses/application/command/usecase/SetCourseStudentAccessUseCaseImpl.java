package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.application.command.port.in.SetCourseStudentAccessUseCase;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class SetCourseStudentAccessUseCaseImpl implements SetCourseStudentAccessUseCase {

    private final CourseRepository courseRepository;
    private final CourseStudentRepository courseStudentRepository;

    public SetCourseStudentAccessUseCaseImpl(CourseRepository courseRepository,
                                             CourseStudentRepository courseStudentRepository) {
        this.courseRepository = courseRepository;
        this.courseStudentRepository = courseStudentRepository;
    }

    @Override
    @Transactional
    public CourseStudent execute(UUID courseId, UUID studentId, boolean accessEnabled, AuthenticatedUser requester) {
        Course course = CoursesCommandSupport.findCourseOrThrow(courseRepository, courseId);
        CoursesCommandSupport.ensureCanManage(course, requester);
        CourseStudent enrollment = courseStudentRepository.findByCourseIdAndStudentId(courseId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("ENROLLMENT_NOT_FOUND", "Student is not enrolled in this course"));
        return courseStudentRepository.save(enrollment.changeAccess(accessEnabled));
    }
}
