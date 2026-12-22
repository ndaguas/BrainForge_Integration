package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.organization.application.query.dto.DepartmentView;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetDepartmentByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.DepartmentReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class GetDepartmentByIdUseCaseImpl implements GetDepartmentByIdUseCase {

    private final DepartmentReadPort departmentReadPort;

    public GetDepartmentByIdUseCaseImpl(DepartmentReadPort departmentReadPort) {
        this.departmentReadPort = departmentReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentView execute(UUID id) {
        return departmentReadPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DEPARTMENT_NOT_FOUND", "Department not found: " + id));
    }
}
