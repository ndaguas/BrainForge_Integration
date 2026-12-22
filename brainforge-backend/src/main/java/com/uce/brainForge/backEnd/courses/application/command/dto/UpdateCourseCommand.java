package com.uce.brainForge.backEnd.courses.application.command.dto;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.UUID;

public record UpdateCourseCommand(
        UUID courseId,
        String title,
        String description,
        UUID academicPeriodId,
        UUID institutionId,
        UUID departmentId,
        UUID professorId,
        String paralelo,
        Boolean active,
        AuthenticatedUser requester
) {
}
