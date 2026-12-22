package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.courses.application.command.dto.SetModuleAccessCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.SetStudentModuleAccessUseCase;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.ModuleAccessRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class SetStudentModuleAccessUseCaseImpl implements SetStudentModuleAccessUseCase {

    private final ModuleAccessRepository moduleAccessRepository;
    private final CourseModuleRepository courseModuleRepository;
    private final CourseRepository courseRepository;
    private final CourseStudentRepository courseStudentRepository;

    public SetStudentModuleAccessUseCaseImpl(ModuleAccessRepository moduleAccessRepository,
                                             CourseModuleRepository courseModuleRepository,
                                             CourseRepository courseRepository,
                                             CourseStudentRepository courseStudentRepository) {
        this.moduleAccessRepository = moduleAccessRepository;
        this.courseModuleRepository = courseModuleRepository;
        this.courseRepository = courseRepository;
        this.courseStudentRepository = courseStudentRepository;
    }

    @Override
    @Transactional
    public ModuleAccess execute(SetModuleAccessCommand command) {
        CourseModule module = CoursesCommandSupport.validateCourseAndModule(
                courseRepository, courseModuleRepository, command.courseId(), command.moduleId(), command.requester()
        );
        if (command.studentId() == null) {
            throw new BusinessRuleException("STUDENT_ID_REQUIRED", "studentId is required");
        }
        if (!courseStudentRepository.existsByCourseIdAndStudentId(module.getCourseId(), command.studentId())) {
            throw new ResourceNotFoundException("ENROLLMENT_NOT_FOUND", "Student is not enrolled in this course");
        }

        UUID actorId = command.requester().userId();
        ModuleAccess updated = moduleAccessRepository.findByModuleIdAndStudentId(module.getId(), command.studentId())
                .map(existing -> command.enabled()
                        ? existing.grant(actorId, command.expiresAt(), command.notes())
                        : existing.revoke(actorId, command.notes()))
                .orElseGet(() -> command.enabled()
                        ? ModuleAccess.createGranted(module.getId(), command.studentId(), actorId, command.expiresAt(), command.notes())
                        : ModuleAccess.createRevoked(module.getId(), command.studentId(), actorId, command.notes()));

        return moduleAccessRepository.save(updated);
    }
}
