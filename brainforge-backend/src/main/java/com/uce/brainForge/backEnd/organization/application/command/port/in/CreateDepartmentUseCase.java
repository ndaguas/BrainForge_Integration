package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.application.command.dto.CreateDepartmentCommand;
import com.uce.brainForge.backEnd.organization.domain.model.Department;

public interface CreateDepartmentUseCase {
    Department execute(CreateDepartmentCommand command);
}
