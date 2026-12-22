package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseView;
import com.uce.brainForge.backEnd.courses.domain.model.Course;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CourseResponse(
        UUID id,
        String title,
        String description,
        UUID academicPeriodId,
        UUID institutionId,
        UUID departmentId,
        UUID professorId,
        UUID createdByUserId,
        String paralelo,
        boolean active,
        String code,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static CourseResponse fromDomain(Course d) {
        return new CourseResponse(
                d.getId(), d.getTitle(), d.getDescription(), d.getAcademicPeriodId(),
                d.getInstitutionId(), d.getDepartmentId(), d.getProfessorId(),
                d.getCreatedByUserId(), d.getParalelo(), d.isActive(), d.getCode(),
                d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static CourseResponse fromView(CourseView v) {
        return new CourseResponse(
                v.id(), v.title(), v.description(), v.academicPeriodId(),
                v.institutionId(), v.departmentId(), v.professorId(),
                v.createdByUserId(), v.paralelo(), v.active(), v.code(),
                v.createdAt(), v.updatedAt()
        );
    }
}
