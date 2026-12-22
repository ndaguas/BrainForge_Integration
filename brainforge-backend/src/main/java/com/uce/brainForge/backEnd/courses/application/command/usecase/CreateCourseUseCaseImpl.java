package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.courses.application.command.dto.CreateCourseCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.CreateCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.out.CourseExternalReferencePort;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreateCourseUseCaseImpl implements CreateCourseUseCase {

    private final CourseRepository courseRepository;
    private final CourseExternalReferencePort externalRefPort;

    public CreateCourseUseCaseImpl(CourseRepository courseRepository, CourseExternalReferencePort externalRefPort) {
        this.courseRepository = courseRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public Course execute(CreateCourseCommand command) {
        Course candidate = Course.createNew(
                command.title(), command.description(), command.academicPeriodId(),
                command.institutionId(), command.departmentId(), command.professorId(),
                command.createdByUserId(), command.paralelo(), command.code()
        );
        CoursesCommandSupport.validateExternalRefs(externalRefPort, candidate.getAcademicPeriodId(),
                candidate.getInstitutionId(), candidate.getDepartmentId(), candidate.getProfessorId());
        courseRepository.findByCode(candidate.getCode()).ifPresent(existing -> {
            throw new ResourceConflictException("COURSE_CODE_EXISTS", "Course code already exists: " + candidate.getCode());
        });
        return courseRepository.save(candidate);
    }
}
