package com.uce.brainForge.backEnd.organization.application.query.port.in;

import com.uce.brainForge.backEnd.organization.application.query.dto.DepartmentView;

import java.util.UUID;

public interface GetDepartmentByIdUseCase {
    DepartmentView execute(UUID id);
}
