package com.uce.brainForge.backEnd.monitoring.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum LogLevel {
    DEBUG,
    INFO,
    WARN,
    ERROR;

    public static LogLevel fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return INFO;
        }
        try {
            return LogLevel.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new BusinessRuleException("INVALID_LOG_LEVEL",
                    "Unsupported log level: " + raw + ". Allowed: DEBUG, INFO, WARN, ERROR");
        }
    }
}
