package com.uce.brainForge.backEnd.monitoring.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.monitoring.application.command.dto.ApplicationRefreshResult;
import com.uce.brainForge.backEnd.monitoring.application.command.port.in.RefreshApplicationStateUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.ApplicationStatusView;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.GrafanaConfigView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetApplicationStatusUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.LoadGrafanaConfigUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/application")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Application Monitoring", description = "Application status, Grafana configuration, and state refresh")
public class ApplicationMonitorController {

    private final GetApplicationStatusUseCase getApplicationStatusUseCase;
    private final LoadGrafanaConfigUseCase loadGrafanaConfigUseCase;
    private final RefreshApplicationStateUseCase refreshApplicationStateUseCase;
    private final SecurityUtils securityUtils;

    public ApplicationMonitorController(GetApplicationStatusUseCase getApplicationStatusUseCase,
                                        LoadGrafanaConfigUseCase loadGrafanaConfigUseCase,
                                        RefreshApplicationStateUseCase refreshApplicationStateUseCase,
                                        SecurityUtils securityUtils) {
        this.getApplicationStatusUseCase = getApplicationStatusUseCase;
        this.loadGrafanaConfigUseCase = loadGrafanaConfigUseCase;
        this.refreshApplicationStateUseCase = refreshApplicationStateUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/status")
    @Operation(summary = "Get current application health, JVM metrics, and database status")
    public ResponseEntity<ApplicationStatusView> getStatus() {
        return ResponseEntity.ok(getApplicationStatusUseCase.execute());
    }

    @GetMapping("/grafana")
    @Operation(summary = "Load Grafana dashboard integration configuration")
    public ResponseEntity<GrafanaConfigView> loadGrafana() {
        return ResponseEntity.ok(loadGrafanaConfigUseCase.execute());
    }

    @PostMapping("/refresh")
    @Operation(summary = "Clear caches and refresh application runtime state")
    public ResponseEntity<ApplicationRefreshResult> refresh(Authentication authentication) {
        UUID actorId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(refreshApplicationStateUseCase.execute(actorId));
    }
}
