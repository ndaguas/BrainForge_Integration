package com.uce.brainForge.backEnd.courses.application.query.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record CourseView(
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
}
