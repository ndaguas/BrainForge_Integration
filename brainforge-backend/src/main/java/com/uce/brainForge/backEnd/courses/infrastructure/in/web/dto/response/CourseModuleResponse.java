package com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.courses.application.query.dto.CourseModuleView;
import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CourseModuleResponse(
        UUID id,
        UUID courseId,
        String moduleKey,
        String title,
        String description,
        int orderIndex,
        String disponibilidadTecnica,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static CourseModuleResponse fromDomain(CourseModule d) {
        return new CourseModuleResponse(
                d.getId(), d.getCourseId(), d.getModuleKey(), d.getTitle(),
                d.getDescription(), d.getOrderIndex(), d.getDisponibilidadTecnica(),
                d.isActive(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static CourseModuleResponse fromView(CourseModuleView v) {
        return new CourseModuleResponse(
                v.id(), v.courseId(), v.moduleKey(), v.title(),
                v.description(), v.orderIndex(), v.disponibilidadTecnica(),
                v.active(), v.createdAt(), v.updatedAt()
        );
    }
}
