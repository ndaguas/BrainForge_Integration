package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.courses.application.command.dto.UpdateCourseCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.UpdateCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.out.CourseExternalReferencePort;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateCourseUseCaseImpl implements UpdateCourseUseCase {

    private final CourseRepository courseRepository;
    private final CourseExternalReferencePort externalRefPort;

    public UpdateCourseUseCaseImpl(CourseRepository courseRepository, CourseExternalReferencePort externalRefPort) {
        this.courseRepository = courseRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public Course execute(UpdateCourseCommand command) {
        Course existing = CoursesCommandSupport.findCourseOrThrow(courseRepository, command.courseId());
        CoursesCommandSupport.ensureCanManage(existing, command.requester());

        Course updated = existing.updateDetails(
                command.title(), command.description(), command.academicPeriodId(),
                command.institutionId(), command.departmentId(), command.professorId(),
                command.paralelo(), command.active()
        );
        CoursesCommandSupport.validateExternalRefs(externalRefPort, updated.getAcademicPeriodId(),
                updated.getInstitutionId(), updated.getDepartmentId(), updated.getProfessorId());
        return courseRepository.save(updated);
    }
}
