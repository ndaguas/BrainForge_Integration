package com.uce.brainForge.backEnd.monitoring.application.query.port.in;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;

import java.util.List;

public interface GetLatestLogsUseCase {
    List<SystemLogView> execute(int limit);
}
