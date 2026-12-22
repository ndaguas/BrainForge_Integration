package com.uce.brainForge.backEnd.monitoring.application.query.port.out;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.GrafanaConfigView;

public interface GrafanaSettingsReadPort {
    GrafanaConfigView loadGrafanaConfig();
}
