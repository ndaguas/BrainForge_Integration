package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.courses.application.command.port.in.EnrollStudentInCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.out.CourseExternalReferencePort;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class EnrollStudentInCourseUseCaseImpl implements EnrollStudentInCourseUseCase {

    private final CourseRepository courseRepository;
    private final CourseStudentRepository courseStudentRepository;
    private final CourseExternalReferencePort externalRefPort;

    public EnrollStudentInCourseUseCaseImpl(CourseRepository courseRepository,
                                            CourseStudentRepository courseStudentRepository,
                                            CourseExternalReferencePort externalRefPort) {
        this.courseRepository = courseRepository;
        this.courseStudentRepository = courseStudentRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public CourseStudent execute(UUID courseId, UUID studentId, AuthenticatedUser requester) {
        Course course = CoursesCommandSupport.findCourseOrThrow(courseRepository, courseId);
        CoursesCommandSupport.ensureCanManage(course, requester);
        if (!course.isActive()) {
            throw new BusinessRuleException("COURSE_INACTIVE", "Cannot enroll students into an inactive course");
        }
        CoursesCommandSupport.ensureStudentRole(externalRefPort, studentId);
        if (courseStudentRepository.existsByCourseIdAndStudentId(courseId, studentId)) {
            throw new ResourceConflictException("ALREADY_ENROLLED", "Student is already enrolled in this course");
        }
        return courseStudentRepository.save(CourseStudent.enroll(courseId, studentId));
    }
}
