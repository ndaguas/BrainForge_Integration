package com.uce.brainForge.backEnd.monitoring.application.query.usecase;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.GrafanaConfigView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.LoadGrafanaConfigUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.GrafanaSettingsReadPort;
import org.springframework.transaction.annotation.Transactional;

@Transactional(readOnly = true)
public class LoadGrafanaConfigUseCaseImpl implements LoadGrafanaConfigUseCase {

    private final GrafanaSettingsReadPort grafanaSettingsReadPort;

    public LoadGrafanaConfigUseCaseImpl(GrafanaSettingsReadPort grafanaSettingsReadPort) {
        this.grafanaSettingsReadPort = grafanaSettingsReadPort;
    }

    @Override
    public GrafanaConfigView execute() {
        return grafanaSettingsReadPort.loadGrafanaConfig();
    }
}
