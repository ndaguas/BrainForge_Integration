package com.uce.brainForge.backEnd.courses.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.courses.application.command.dto.SetModuleAccessCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.out.CourseExternalReferencePort;
import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.ModuleAccessRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

final class CoursesCommandSupport {

    private CoursesCommandSupport() {
    }

    static Course findCourseOrThrow(CourseRepository courseRepository, UUID courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course not found: " + courseId));
    }

    static void ensureCanManage(Course course, AuthenticatedUser requester) {
        if (requester == null) {
            throw new ForbiddenException("COURSE_FORBIDDEN", "Requester context missing");
        }
        if (requester.isAdmin()) {
            return;
        }
        if (!requester.isProfessor() || !course.isManagedBy(requester.userId())) {
            throw new ForbiddenException("COURSE_FORBIDDEN", "You do not have permission to manage this course");
        }
    }

    static void ensureStudentRole(CourseExternalReferencePort externalRefPort, UUID studentId) {
        UserRole role = externalRefPort.findUserRole(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "Student not found: " + studentId));
        if (role != UserRole.STUDENT) {
            throw new BusinessRuleException("INVALID_STUDENT_ROLE", "User must have STUDENT role to enroll in a course");
        }
    }

    static void validateExternalRefs(CourseExternalReferencePort externalRefPort,
                                     UUID academicPeriodId,
                                     UUID institutionId,
                                     UUID departmentId,
                                     UUID professorId) {
        if (!externalRefPort.academicPeriodExists(academicPeriodId)) {
            throw new ResourceNotFoundException("ACADEMIC_PERIOD_NOT_FOUND", "Academic period not found: " + academicPeriodId);
        }
        if (institutionId != null && !externalRefPort.institutionExists(institutionId)) {
            throw new ResourceNotFoundException("INSTITUTION_NOT_FOUND", "Institution not found: " + institutionId);
        }
        if (departmentId != null && !externalRefPort.departmentExists(departmentId)) {
            throw new ResourceNotFoundException("DEPARTMENT_NOT_FOUND", "Department not found: " + departmentId);
        }
        if (professorId != null) {
            UserRole role = externalRefPort.findUserRole(professorId)
                    .orElseThrow(() -> new ResourceNotFoundException("USER_NOT_FOUND", "Professor not found: " + professorId));
            if (role != UserRole.PROFESSOR && role != UserRole.ADMIN) {
                throw new BusinessRuleException("INVALID_PROFESSOR_ROLE", "Assigned professor must have PROFESSOR or ADMIN role");
            }
        }
    }

    static void validateModuleUniqueness(CourseModuleRepository courseModuleRepository,
                                         CourseModule candidate,
                                         UUID excludeId) {
        courseModuleRepository.findByCourseIdAndOrderIndex(candidate.getCourseId(), candidate.getOrderIndex())
                .filter(other -> excludeId == null || !other.getId().equals(excludeId))
                .ifPresent(other -> {
                    throw new ResourceConflictException("MODULE_ORDER_EXISTS",
                            "A module with orderIndex " + candidate.getOrderIndex() + " already exists in this course");
                });
        if (candidate.getModuleKey() != null) {
            courseModuleRepository.findByCourseIdAndModuleKey(candidate.getCourseId(), candidate.getModuleKey())
                    .filter(other -> excludeId == null || !other.getId().equals(excludeId))
                    .ifPresent(other -> {
                        throw new ResourceConflictException("MODULE_KEY_EXISTS",
                                "A module with key '" + candidate.getModuleKey() + "' already exists in this course");
                    });
        }
    }

    static CourseModule validateCourseAndModule(CourseRepository courseRepository,
                                                CourseModuleRepository courseModuleRepository,
                                                UUID courseId,
                                                UUID moduleId,
                                                AuthenticatedUser requester) {
        Course course = findCourseOrThrow(courseRepository, courseId);
        ensureCanManage(course, requester);
        CourseModule module = courseModuleRepository.findById(moduleId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_MODULE_NOT_FOUND", "Course module not found: " + moduleId));
        if (!module.getCourseId().equals(courseId)) {
            throw new BusinessRuleException("MODULE_NOT_IN_COURSE", "Module does not belong to the specified course");
        }
        return module;
    }

    static List<ModuleAccess> updateBulkModuleAccess(SetModuleAccessCommand command,
                                                     boolean grant,
                                                     ModuleAccessRepository moduleAccessRepository,
                                                     CourseModuleRepository courseModuleRepository,
                                                     CourseRepository courseRepository,
                                                     CourseStudentRepository courseStudentRepository) {
        CourseModule module = validateCourseAndModule(
                courseRepository, courseModuleRepository, command.courseId(), command.moduleId(), command.requester()
        );
        List<UUID> studentIds = courseStudentRepository.findStudentIdsByCourseId(module.getCourseId());
        if (studentIds.isEmpty()) {
            return List.of();
        }

        Map<UUID, ModuleAccess> existingByStudent = moduleAccessRepository
                .findByModuleIdAndStudentIdIn(module.getId(), studentIds)
                .stream()
                .collect(Collectors.toMap(ModuleAccess::getStudentId, Function.identity()));

        UUID actorId = command.requester().userId();
        List<ModuleAccess> toSave = new ArrayList<>(studentIds.size());
        for (UUID studentId : studentIds) {
            ModuleAccess existing = existingByStudent.get(studentId);
            if (existing != null) {
                toSave.add(grant
                        ? existing.grant(actorId, command.expiresAt(), command.notes())
                        : existing.revoke(actorId, command.notes()));
            } else {
                toSave.add(grant
                        ? ModuleAccess.createGranted(module.getId(), studentId, actorId, command.expiresAt(), command.notes())
                        : ModuleAccess.createRevoked(module.getId(), studentId, actorId, command.notes()));
            }
        }
        return moduleAccessRepository.saveAll(toSave);
    }
}
