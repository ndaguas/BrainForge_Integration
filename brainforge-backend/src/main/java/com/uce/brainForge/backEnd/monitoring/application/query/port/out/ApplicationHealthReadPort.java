package com.uce.brainForge.backEnd.monitoring.application.query.port.out;

import com.uce.brainForge.backEnd.monitoring.application.query.dto.ApplicationStatusView;

public interface ApplicationHealthReadPort {
    ApplicationStatusView inspectStatus();
}
