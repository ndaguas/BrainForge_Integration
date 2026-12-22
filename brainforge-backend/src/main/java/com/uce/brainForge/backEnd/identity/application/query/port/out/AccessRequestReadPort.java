package com.uce.brainForge.backEnd.identity.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.identity.application.query.dto.AccessRequestView;

import java.util.Optional;
import java.util.UUID;

public interface AccessRequestReadPort {
    Optional<AccessRequestView> findById(UUID id);

    Optional<AccessRequestView> findByUserId(UUID userId);

    PageResult<AccessRequestView> findFiltered(String status, UUID institutionId, PageQuery pageQuery);
}
