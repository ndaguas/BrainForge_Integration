package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;
import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseModuleEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseStudentEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseStudentId;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.ModuleAccessEntity;

public final class CoursesPersistenceMapper {

    private CoursesPersistenceMapper() {
    }

    public static Course toDomain(CourseEntity e) {
        return Course.builder()
                .id(e.getId())
                .title(e.getTitle())
                .description(e.getDescription())
                .academicPeriodId(e.getAcademicPeriodId())
                .institutionId(e.getInstitutionId())
                .departmentId(e.getDepartmentId())
                .professorId(e.getProfessorId())
                .createdByUserId(e.getCreatedBy())
                .paralelo(e.getParalelo())
                .active(e.isActive())
                .code(e.getCode())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static CourseEntity toEntity(Course d) {
        CourseEntity e = new CourseEntity();
        e.setId(d.getId());
        e.setTitle(d.getTitle());
        e.setDescription(d.getDescription());
        e.setAcademicPeriodId(d.getAcademicPeriodId());
        e.setInstitutionId(d.getInstitutionId());
        e.setDepartmentId(d.getDepartmentId());
        e.setProfessorId(d.getProfessorId());
        e.setCreatedBy(d.getCreatedByUserId());
        e.setParalelo(d.getParalelo());
        e.setActive(d.isActive());
        e.setCode(d.getCode());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static CourseModule toDomain(CourseModuleEntity e) {
        return CourseModule.builder()
                .id(e.getId())
                .courseId(e.getCourseId())
                .moduleKey(e.getModuleKey())
                .title(e.getTitle())
                .description(e.getDescription())
                .orderIndex(e.getOrderIndex())
                .disponibilidadTecnica(e.getDisponibilidadTecnica())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static CourseModuleEntity toEntity(CourseModule d) {
        CourseModuleEntity e = new CourseModuleEntity();
        e.setId(d.getId());
        e.setCourseId(d.getCourseId());
        e.setModuleKey(d.getModuleKey());
        e.setTitle(d.getTitle());
        e.setDescription(d.getDescription());
        e.setOrderIndex(d.getOrderIndex());
        e.setDisponibilidadTecnica(d.getDisponibilidadTecnica());
        e.setActive(d.isActive());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static CourseStudent toDomain(CourseStudentEntity e) {
        return CourseStudent.builder()
                .courseId(e.getId().getCourseId())
                .studentId(e.getId().getStudentId())
                .enrollmentNumber(e.getEnrollmentNumber())
                .accessEnabled(e.isAccessEnabled())
                .enrolledAt(e.getEnrolledAt())
                .build();
    }

    public static CourseStudentEntity toEntity(CourseStudent d) {
        CourseStudentEntity e = new CourseStudentEntity();
        e.setId(new CourseStudentId(d.getCourseId(), d.getStudentId()));
        e.setEnrollmentNumber(d.getEnrollmentNumber());
        e.setAccessEnabled(d.isAccessEnabled());
        e.setEnrolledAt(d.getEnrolledAt());
        return e;
    }

    public static ModuleAccess toDomain(ModuleAccessEntity e) {
        return ModuleAccess.builder()
                .id(e.getId())
                .moduleId(e.getModuleId())
                .studentId(e.getStudentId())
                .enabled(e.isEnabled())
                .enabledByUserId(e.getEnabledBy())
                .enabledAt(e.getEnabledAt())
                .disabledAt(e.getDisabledAt())
                .expiresAt(e.getExpiresAt())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static ModuleAccessEntity toEntity(ModuleAccess d) {
        ModuleAccessEntity e = new ModuleAccessEntity();
        e.setId(d.getId());
        e.setModuleId(d.getModuleId());
        e.setStudentId(d.getStudentId());
        e.setEnabled(d.isEnabled());
        e.setEnabledBy(d.getEnabledByUserId());
        e.setEnabledAt(d.getEnabledAt());
        e.setDisabledAt(d.getDisabledAt());
        e.setExpiresAt(d.getExpiresAt());
        e.setNotes(d.getNotes());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }
}
