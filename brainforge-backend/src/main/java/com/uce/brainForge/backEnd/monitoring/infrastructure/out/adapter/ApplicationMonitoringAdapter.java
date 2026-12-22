package com.uce.brainForge.backEnd.monitoring.infrastructure.out.adapter;

import com.uce.brainForge.backEnd.common.application.query.port.in.GetAppSettingByKeyUseCase;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.monitoring.application.command.port.out.ApplicationStateCommandPort;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.ApplicationStatusView;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.GrafanaConfigView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.ApplicationHealthReadPort;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.GrafanaSettingsReadPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class ApplicationMonitoringAdapter
        implements ApplicationHealthReadPort, ApplicationStateCommandPort, GrafanaSettingsReadPort {

    private static final Logger log = LoggerFactory.getLogger(ApplicationMonitoringAdapter.class);
    private static final String GRAFANA_SETTING_KEY = "monitoring.grafana";

    private final DataSource dataSource;
    private final ObjectProvider<CacheManager> cacheManagerProvider;
    private final GetAppSettingByKeyUseCase getAppSettingByKeyUseCase;
    private final String applicationName;
    private final String defaultGrafanaBaseUrl;
    private final String defaultGrafanaDashboardUrl;

    public ApplicationMonitoringAdapter(
            DataSource dataSource,
            ObjectProvider<CacheManager> cacheManagerProvider,
            GetAppSettingByKeyUseCase getAppSettingByKeyUseCase,
            @Value("${spring.application.name:brainforge-backend}") String applicationName,
            @Value("${app.monitoring.grafana.base-url:http://localhost:3000}") String defaultGrafanaBaseUrl,
            @Value("${app.monitoring.grafana.dashboard-url:http://localhost:3000/d/brainforge-overview}") String defaultGrafanaDashboardUrl) {
        this.dataSource = dataSource;
        this.cacheManagerProvider = cacheManagerProvider;
        this.getAppSettingByKeyUseCase = getAppSettingByKeyUseCase;
        this.applicationName = applicationName;
        this.defaultGrafanaBaseUrl = defaultGrafanaBaseUrl;
        this.defaultGrafanaDashboardUrl = defaultGrafanaDashboardUrl;
    }

    @Override
    public ApplicationStatusView inspectStatus() {
        boolean dbHealthy = isDatabaseHealthy();
        Runtime runtime = Runtime.getRuntime();
        long usedMemoryMb = (runtime.totalMemory() - runtime.freeMemory()) / (1024 * 1024);
        long maxMemoryMb = runtime.maxMemory() / (1024 * 1024);
        long uptimeSeconds = ManagementFactory.getRuntimeMXBean().getUptime() / 1000L;
        int activeThreads = ManagementFactory.getThreadMXBean().getThreadCount();
        List<String> caches = listCacheNames();

        return new ApplicationStatusView(
                dbHealthy ? "UP" : "DEGRADED",
                applicationName,
                System.getProperty("java.version"),
                dbHealthy,
                uptimeSeconds,
                usedMemoryMb,
                maxMemoryMb,
                activeThreads,
                runtime.availableProcessors(),
                caches,
                OffsetDateTime.now(ZoneOffset.UTC)
        );
    }

    @Override
    public List<String> clearAllCaches() {
        CacheManager cacheManager = cacheManagerProvider.getIfAvailable();
        if (cacheManager == null) {
            return List.of();
        }
        List<String> cleared = new ArrayList<>();
        for (String name : cacheManager.getCacheNames()) {
            Cache cache = cacheManager.getCache(name);
            if (cache != null) {
                cache.clear();
                cleared.add(name);
            }
        }
        return List.copyOf(cleared);
    }

    @Override
    public boolean isDatabaseHealthy() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(2);
        } catch (Exception ex) {
            log.warn("Database health check failed: {}", ex.getMessage());
            return false;
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public GrafanaConfigView loadGrafanaConfig() {
        String baseUrl = defaultGrafanaBaseUrl;
        String dashboardUrl = defaultGrafanaDashboardUrl;
        boolean enabled = true;
        Map<String, Object> panels = new LinkedHashMap<>();

        try {
            var setting = getAppSettingByKeyUseCase.execute(GRAFANA_SETTING_KEY);
            if (setting.value() instanceof Map<?, ?> map) {
                if (map.get("enabled") instanceof Boolean b) {
                    enabled = b;
                }
                if (map.get("baseUrl") instanceof String s && !s.isBlank()) {
                    baseUrl = s;
                }
                if (map.get("dashboardUrl") instanceof String s && !s.isBlank()) {
                    dashboardUrl = s;
                }
                if (map.get("panels") instanceof Map<?, ?> p) {
                    panels.putAll((Map<String, Object>) p);
                }
            }
        } catch (ResourceNotFoundException ignored) {
            // Fall back to default Grafana configuration
        }

        return new GrafanaConfigView(enabled, baseUrl, dashboardUrl, "/actuator/prometheus", Map.copyOf(panels));
    }

    private List<String> listCacheNames() {
        CacheManager cacheManager = cacheManagerProvider.getIfAvailable();
        if (cacheManager == null) {
            return List.of();
        }
        return List.copyOf(cacheManager.getCacheNames());
    }
}
