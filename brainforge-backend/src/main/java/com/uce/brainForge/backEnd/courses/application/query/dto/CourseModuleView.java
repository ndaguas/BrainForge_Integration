package com.uce.brainForge.backEnd.courses.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CourseModuleView(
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
}
