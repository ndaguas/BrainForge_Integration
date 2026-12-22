package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckDepartmentExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.DepartmentReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class CheckDepartmentExistsUseCaseImpl implements CheckDepartmentExistsUseCase {

    private final DepartmentReadPort departmentReadPort;

    public CheckDepartmentExistsUseCaseImpl(DepartmentReadPort departmentReadPort) {
        this.departmentReadPort = departmentReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean execute(UUID id) {
        return id != null && departmentReadPort.existsById(id);
    }
}
