package com.uce.brainForge.backEnd.courses.application.command.dto;

import java.util.UUID;

public record CreateCourseCommand(
        String title,
        String description,
        UUID academicPeriodId,
        UUID institutionId,
        UUID departmentId,
        UUID professorId,
        UUID createdByUserId,
        String paralelo,
        String code
) {
}
