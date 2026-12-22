package com.uce.brainForge.backEnd.organization.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.AcademicPeriodView;

import java.util.Optional;
import java.util.UUID;

public interface AcademicPeriodReadPort {
    Optional<AcademicPeriodView> findById(UUID id);

    boolean existsById(UUID id);

    PageResult<AcademicPeriodView> findAll(UUID institutionId, Boolean activeOnly, Boolean visibleOnly, PageQuery pageQuery);
}
