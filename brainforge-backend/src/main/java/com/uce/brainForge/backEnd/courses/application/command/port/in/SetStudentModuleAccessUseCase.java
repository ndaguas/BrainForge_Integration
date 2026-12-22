package com.uce.brainForge.backEnd.courses.application.command.port.in;

import com.uce.brainForge.backEnd.courses.application.command.dto.SetModuleAccessCommand;
import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;

public interface SetStudentModuleAccessUseCase {
    ModuleAccess execute(SetModuleAccessCommand command);
}
