package com.uce.brainForge.backEnd.courses.application.command.dto;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.UUID;

public record UpdateCourseModuleCommand(
        UUID moduleId,
        String moduleKey,
        String title,
        String description,
        Integer orderIndex,
        String disponibilidadTecnica,
        Boolean active,
        AuthenticatedUser requester
) {
}
