package com.uce.brainForge.backEnd.organization.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.query.dto.InstitutionView;

import java.util.Optional;
import java.util.UUID;

public interface InstitutionReadPort {
    Optional<InstitutionView> findById(UUID id);

    boolean existsById(UUID id);

    PageResult<InstitutionView> findAll(Boolean activeOnly, PageQuery pageQuery);
}
