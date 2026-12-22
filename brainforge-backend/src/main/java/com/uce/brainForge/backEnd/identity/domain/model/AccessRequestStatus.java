package com.uce.brainForge.backEnd.identity.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum AccessRequestStatus {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected");

    private final String dbValue;

    AccessRequestStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static AccessRequestStatus fromDbValue(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new BusinessRuleException("INVALID_ACCESS_REQUEST_STATUS", "Access request status must not be blank");
        }
        String normalized = rawValue.trim().toLowerCase(Locale.ROOT);
        for (AccessRequestStatus status : values()) {
            if (status.dbValue.equals(normalized)) {
                return status;
            }
        }
        throw new BusinessRuleException("INVALID_ACCESS_REQUEST_STATUS", "Unsupported access request status: " + rawValue);
    }
}
