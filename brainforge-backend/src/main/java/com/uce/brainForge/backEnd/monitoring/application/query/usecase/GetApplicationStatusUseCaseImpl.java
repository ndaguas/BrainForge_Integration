package com.uce.brainForge.backEnd.monitoring.application.query.usecase;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.ApplicationStatusView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetApplicationStatusUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.ApplicationHealthReadPort;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class GetApplicationStatusUseCaseImpl implements GetApplicationStatusUseCase {

    private final ApplicationHealthReadPort applicationHealthReadPort;

    public GetApplicationStatusUseCaseImpl(ApplicationHealthReadPort applicationHealthReadPort) {
        this.applicationHealthReadPort = applicationHealthReadPort;
    }

    @Override
    public ApplicationStatusView execute() {
        return applicationHealthReadPort.inspectStatus();
    }
}
