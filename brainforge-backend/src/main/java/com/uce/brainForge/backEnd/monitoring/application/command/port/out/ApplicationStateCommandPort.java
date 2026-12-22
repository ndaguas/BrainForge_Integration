package com.uce.brainForge.backEnd.monitoring.application.command.port.out;

import java.util.List;

public interface ApplicationStateCommandPort {
    List<String> clearAllCaches();

    boolean isDatabaseHealthy();
}
