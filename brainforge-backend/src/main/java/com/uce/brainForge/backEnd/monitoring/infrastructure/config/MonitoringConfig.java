package com.uce.brainForge.backEnd.monitoring.infrastructure.config;

import com.uce.brainForge.backEnd.monitoring.application.command.port.in.RecordSystemLogUseCase;
import com.uce.brainForge.backEnd.monitoring.application.command.port.in.RefreshApplicationStateUseCase;
import com.uce.brainForge.backEnd.monitoring.application.command.port.out.ApplicationStateCommandPort;
import com.uce.brainForge.backEnd.monitoring.application.command.usecase.RecordSystemLogUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.application.command.usecase.RefreshApplicationStateUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetApplicationStatusUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetLatestLogsUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetLogDetailUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetSystemLogsUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.LoadGrafanaConfigUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.ApplicationHealthReadPort;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.GrafanaSettingsReadPort;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.SystemLogReadPort;
import com.uce.brainForge.backEnd.monitoring.application.query.usecase.GetApplicationStatusUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.application.query.usecase.GetLatestLogsUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.application.query.usecase.GetLogDetailUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.application.query.usecase.GetSystemLogsUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.application.query.usecase.LoadGrafanaConfigUseCaseImpl;
import com.uce.brainForge.backEnd.monitoring.domain.repository.SystemLogRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MonitoringConfig {

    @Bean
    public RecordSystemLogUseCase recordSystemLogUseCase(SystemLogRepository systemLogRepository) {
        return new RecordSystemLogUseCaseImpl(systemLogRepository);
    }

    @Bean
    public RefreshApplicationStateUseCase refreshApplicationStateUseCase(
            ApplicationStateCommandPort applicationStateCommandPort,
            SystemLogRepository systemLogRepository) {
        return new RefreshApplicationStateUseCaseImpl(applicationStateCommandPort, systemLogRepository);
    }

    @Bean
    public GetSystemLogsUseCase getSystemLogsUseCase(SystemLogReadPort systemLogReadPort) {
        return new GetSystemLogsUseCaseImpl(systemLogReadPort);
    }

    @Bean
    public GetLatestLogsUseCase getLatestLogsUseCase(SystemLogReadPort systemLogReadPort) {
        return new GetLatestLogsUseCaseImpl(systemLogReadPort);
    }

    @Bean
    public GetLogDetailUseCase getLogDetailUseCase(SystemLogReadPort systemLogReadPort) {
        return new GetLogDetailUseCaseImpl(systemLogReadPort);
    }

    @Bean
    public GetApplicationStatusUseCase getApplicationStatusUseCase(ApplicationHealthReadPort applicationHealthReadPort) {
        return new GetApplicationStatusUseCaseImpl(applicationHealthReadPort);
    }

    @Bean
    public LoadGrafanaConfigUseCase loadGrafanaConfigUseCase(GrafanaSettingsReadPort grafanaSettingsReadPort) {
        return new LoadGrafanaConfigUseCaseImpl(grafanaSettingsReadPort);
    }
}
