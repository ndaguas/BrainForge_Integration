package com.uce.brainForge.backEnd.identity.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.identity.application.query.dto.AccessRequestView;

import java.util.UUID;

public interface ListAccessRequestsUseCase {
    PageResult<AccessRequestView> execute(String status, UUID institutionId, PageQuery pageQuery);
}
