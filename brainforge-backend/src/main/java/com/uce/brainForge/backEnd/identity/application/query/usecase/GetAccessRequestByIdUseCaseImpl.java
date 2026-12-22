package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.query.dto.AccessRequestView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetAccessRequestByIdUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.AccessRequestReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetAccessRequestByIdUseCaseImpl implements GetAccessRequestByIdUseCase {

    private final AccessRequestReadPort accessRequestReadPort;

    public GetAccessRequestByIdUseCaseImpl(AccessRequestReadPort accessRequestReadPort) {
        this.accessRequestReadPort = accessRequestReadPort;
    }

    @Override
    public AccessRequestView execute(UUID id) {
        return accessRequestReadPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ACCESS_REQUEST_NOT_FOUND", "Access request not found: " + id));
    }
}
