package com.uce.brainForge.backEnd.monitoring.application.query.port.in;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.ApplicationStatusView;

public interface GetApplicationStatusUseCase {
    ApplicationStatusView execute();
}
