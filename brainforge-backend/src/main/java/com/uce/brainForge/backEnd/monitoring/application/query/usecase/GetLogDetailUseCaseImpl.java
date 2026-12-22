package com.uce.brainForge.backEnd.monitoring.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetLogDetailUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.SystemLogReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Transactional(readOnly = true)
public class GetLogDetailUseCaseImpl implements GetLogDetailUseCase {

    private final SystemLogReadPort systemLogReadPort;

    public GetLogDetailUseCaseImpl(SystemLogReadPort systemLogReadPort) {
        this.systemLogReadPort = systemLogReadPort;
    }

    @Override
    public SystemLogView execute(UUID id) {
        return systemLogReadPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SYSTEM_LOG_NOT_FOUND", "System log not found: " + id));
    }
}
