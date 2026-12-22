package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;

import java.util.UUID;

public interface DeleteCourseModuleUseCase {
    void execute(UUID moduleId, AuthenticatedUser requester);
}
