package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.courses.application.command.dto.SetModuleAccessCommand;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;

import java.util.List;

public interface RevokeModuleAccessFromCourseUseCase {
    List<ModuleAccess> execute(SetModuleAccessCommand command);
}
