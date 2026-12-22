package com.uce.brainForge.backEnd.monitoring.application.query.port.in;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;

import java.util.UUID;

public interface GetLogDetailUseCase {
    SystemLogView execute(UUID id);
}
