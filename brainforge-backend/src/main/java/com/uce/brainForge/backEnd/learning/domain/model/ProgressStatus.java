package com.uce.brainForge.backEnd.learning.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum ProgressStatus {
    NOT_STARTED("not_started"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed");

    private final String dbValue;

    ProgressStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static ProgressStatus fromDbValue(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return NOT_STARTED;
        }
        String normalized = rawValue.trim().toLowerCase(Locale.ROOT);
        for (ProgressStatus status : values()) {
            if (status.dbValue.equals(normalized)) {
                return status;
            }
        }
        throw new BusinessRuleException("INVALID_PROGRESS_STATUS",
                "Unsupported progress status: " + rawValue + ". Allowed: not_started, in_progress, completed");
    }
}
