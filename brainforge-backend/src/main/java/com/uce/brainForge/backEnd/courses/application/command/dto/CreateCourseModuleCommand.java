package com.uce.brainForge.backEnd.courses.application.command.dto;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.UUID;

public record CreateCourseModuleCommand(
        UUID courseId,
        String moduleKey,
        String title,
        String description,
        Integer orderIndex,
        String disponibilidadTecnica,
        AuthenticatedUser requester
) {
}
