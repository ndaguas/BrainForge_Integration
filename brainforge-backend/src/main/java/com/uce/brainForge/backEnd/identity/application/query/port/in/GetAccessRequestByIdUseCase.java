package com.uce.brainForge.backEnd.identity.application.query.port.in;

import com.uce.brainForge.backEnd.identity.application.query.dto.AccessRequestView;

import java.util.UUID;

public interface GetAccessRequestByIdUseCase {
    AccessRequestView execute(UUID id);
}
