package com.uce.brainForge.backEnd.monitoring.application.query.dto;

import java.util.Map;

public record GrafanaConfigView(
        boolean enabled,
        String baseUrl,
        String dashboardUrl,
        String prometheusEndpoint,
        Map<String, Object> panels
) {
}
