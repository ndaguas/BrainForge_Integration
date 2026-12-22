package com.uce.brainForge.backEnd.monitoring.application.command.usecase;

import com.uce.brainForge.backEnd.monitoring.application.command.dto.ApplicationRefreshResult;
import com.uce.brainForge.backEnd.monitoring.application.command.port.in.RefreshApplicationStateUseCase;
import com.uce.brainForge.backEnd.monitoring.application.command.port.out.ApplicationStateCommandPort;
import com.uce.brainForge.backEnd.monitoring.domain.model.LogLevel;
import com.uce.brainForge.backEnd.monitoring.domain.model.SystemLog;
import com.uce.brainForge.backEnd.monitoring.domain.repository.SystemLogRepository;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class RefreshApplicationStateUseCaseImpl implements RefreshApplicationStateUseCase {

    private final ApplicationStateCommandPort applicationStateCommandPort;
    private final SystemLogRepository systemLogRepository;

    public RefreshApplicationStateUseCaseImpl(ApplicationStateCommandPort applicationStateCommandPort,
                                              SystemLogRepository systemLogRepository) {
        this.applicationStateCommandPort = applicationStateCommandPort;
        this.systemLogRepository = systemLogRepository;
    }

    @Override
    @Transactional
    public ApplicationRefreshResult execute(UUID actorUserId) {
        List<String> clearedCaches = applicationStateCommandPort.clearAllCaches();
        boolean dbHealthy = applicationStateCommandPort.isDatabaseHealthy();
        String status = dbHealthy ? "UP" : "DEGRADED";

        systemLogRepository.save(SystemLog.create(
                LogLevel.INFO,
                "monitoring",
                "REFRESH_APPLICATION_STATE",
                actorUserId,
                "application",
                "brainforge-backend",
                "Application state refreshed and caches cleared",
                Map.of("clearedCaches", clearedCaches, "databaseHealthy", dbHealthy),
                null
        ));

        return new ApplicationRefreshResult(status, clearedCaches, dbHealthy, OffsetDateTime.now(ZoneOffset.UTC));
    }
}
