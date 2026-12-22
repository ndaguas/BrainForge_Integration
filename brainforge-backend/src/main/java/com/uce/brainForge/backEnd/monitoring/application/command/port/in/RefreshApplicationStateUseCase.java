package com.uce.brainForge.backEnd.monitoring.application.command.port.in;

import com.uce.brainForge.backEnd.monitoring.application.command.dto.ApplicationRefreshResult;

import java.util.UUID;

public interface RefreshApplicationStateUseCase {
    ApplicationRefreshResult execute(UUID actorUserId);
}
