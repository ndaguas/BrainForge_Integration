package com.uce.brainForge.backEnd.monitoring.application.query.port.in;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.GrafanaConfigView;

public interface LoadGrafanaConfigUseCase {
    GrafanaConfigView execute();
}
