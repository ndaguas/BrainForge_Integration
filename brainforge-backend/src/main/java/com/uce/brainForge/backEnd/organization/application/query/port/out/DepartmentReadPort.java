package com.uce.brainForge.backEnd.organization.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.DepartmentView;

import java.util.Optional;
import java.util.UUID;

public interface DepartmentReadPort {
    Optional<DepartmentView> findById(UUID id);

    boolean existsById(UUID id);

    PageResult<DepartmentView> findAll(UUID institutionId, Boolean activeOnly, PageQuery pageQuery);
}
