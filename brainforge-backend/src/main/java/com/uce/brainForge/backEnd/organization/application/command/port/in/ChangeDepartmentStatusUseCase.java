package com.uce.brainForge.backEnd.organization.application.command.port.in;

import com.uce.brainForge.backEnd.organization.domain.model.Department;

import java.util.UUID;

public interface ChangeDepartmentStatusUseCase {
    Department execute(UUID id, boolean active);
}
