package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.query.dto.AccessRequestView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetMyAccessRequestUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.AccessRequestReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetMyAccessRequestUseCaseImpl implements GetMyAccessRequestUseCase {

    private final AccessRequestReadPort accessRequestReadPort;

    public GetMyAccessRequestUseCaseImpl(AccessRequestReadPort accessRequestReadPort) {
        this.accessRequestReadPort = accessRequestReadPort;
    }

    @Override
    public AccessRequestView execute(UUID userId) {
        return accessRequestReadPort.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("ACCESS_REQUEST_NOT_FOUND",
                        "No access request found for user: " + userId));
    }
}
