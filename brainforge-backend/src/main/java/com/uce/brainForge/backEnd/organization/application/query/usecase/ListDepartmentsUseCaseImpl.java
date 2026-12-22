package com.uce.brainForge.backEnd.organization.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.DepartmentView;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListDepartmentsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.DepartmentReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ListDepartmentsUseCaseImpl implements ListDepartmentsUseCase {

    private final DepartmentReadPort departmentReadPort;

    public ListDepartmentsUseCaseImpl(DepartmentReadPort departmentReadPort) {
        this.departmentReadPort = departmentReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<DepartmentView> execute(UUID institutionId, Boolean activeOnly, PageQuery pageQuery) {
        return departmentReadPort.findAll(institutionId, activeOnly, pageQuery);
    }
}
