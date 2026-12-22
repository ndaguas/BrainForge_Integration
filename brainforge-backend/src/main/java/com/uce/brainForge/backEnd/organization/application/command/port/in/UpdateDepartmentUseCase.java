package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateDepartmentCommand;
import com.uce.brainForge.backEnd.organization.domain.model.Department;

public interface UpdateDepartmentUseCase {
    Department execute(UpdateDepartmentCommand command);
}
