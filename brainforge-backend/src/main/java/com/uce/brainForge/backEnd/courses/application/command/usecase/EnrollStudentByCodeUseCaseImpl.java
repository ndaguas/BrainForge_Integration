package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.courses.application.command.port.in.EnrollStudentByCodeUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.out.CourseExternalReferencePort;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class EnrollStudentByCodeUseCaseImpl implements EnrollStudentByCodeUseCase {

    private final CourseRepository courseRepository;
    private final CourseStudentRepository courseStudentRepository;
    private final CourseExternalReferencePort externalRefPort;

    public EnrollStudentByCodeUseCaseImpl(CourseRepository courseRepository,
                                          CourseStudentRepository courseStudentRepository,
                                          CourseExternalReferencePort externalRefPort) {
        this.courseRepository = courseRepository;
        this.courseStudentRepository = courseStudentRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public CourseStudent execute(String courseCode, UUID studentId) {
        if (courseCode == null || courseCode.isBlank()) {
            throw new BusinessRuleException("INVALID_COURSE_CODE", "Course code must not be blank");
        }
        Course course = courseRepository.findByCode(courseCode.trim())
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course not found with code: " + courseCode));
        if (!course.isActive()) {
            throw new BusinessRuleException("COURSE_INACTIVE", "Course is not currently active for enrollment");
        }
        CoursesCommandSupport.ensureStudentRole(externalRefPort, studentId);
        if (courseStudentRepository.existsByCourseIdAndStudentId(course.getId(), studentId)) {
            throw new ResourceConflictException("ALREADY_ENROLLED", "Student is already enrolled in this course");
        }
        return courseStudentRepository.save(CourseStudent.enroll(course.getId(), studentId));
    }
}
