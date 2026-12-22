package com.uce.brainForge.backEnd.organization.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.DepartmentView;

import java.util.UUID;

public interface ListDepartmentsUseCase {
    PageResult<DepartmentView> execute(UUID institutionId, Boolean activeOnly, PageQuery pageQuery);
}
