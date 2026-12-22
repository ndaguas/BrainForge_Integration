package com.uce.brainForge.backEnd.notifications.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum NotificationType {
    COURSE("course"),
    ACTIVITY("activity"),
    EVALUATION("evaluation"),
    MODULE_ACCESS("module_access"),
    SYSTEM("system");

    private final String dbValue;

    NotificationType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static NotificationType fromDbValue(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return SYSTEM;
        }
        String normalized = rawValue.trim().toLowerCase(Locale.ROOT);
        for (NotificationType type : values()) {
            if (type.dbValue.equals(normalized)) {
                return type;
            }
        }
        throw new BusinessRuleException("INVALID_NOTIFICATION_TYPE",
                "Unsupported notification type: " + rawValue + ". Allowed: course, activity, evaluation, module_access, system");
    }
}
