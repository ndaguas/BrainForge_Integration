package com.uce.brainForge.backEnd.monitoring.application.query.usecase;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetLatestLogsUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.SystemLogReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional(readOnly = true)
public class GetLatestLogsUseCaseImpl implements GetLatestLogsUseCase {

    private final SystemLogReadPort systemLogReadPort;

    public GetLatestLogsUseCaseImpl(SystemLogReadPort systemLogReadPort) {
        this.systemLogReadPort = systemLogReadPort;
    }

    @Override
    public List<SystemLogView> execute(int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 100));
        return systemLogReadPort.findLatest(safeLimit);
    }
}
