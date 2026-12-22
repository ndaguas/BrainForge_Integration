package com.uce.brainForge.backEnd.common.shared;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum DeliveryStatus {
    PENDING("pending"),
    IN_PROGRESS("in_progress"),
    COMPLETED("completed"),
    SUBMITTED("submitted"),
    GRADED("graded");

    private final String dbValue;

    DeliveryStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public boolean isTerminal() {
        return this == COMPLETED || this == SUBMITTED || this == GRADED;
    }

    public static DeliveryStatus fromDbValue(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new BusinessRuleException("INVALID_DELIVERY_STATUS", "Delivery status must not be blank");
        }
        String normalized = rawValue.trim().toLowerCase(Locale.ROOT);
        for (DeliveryStatus status : values()) {
            if (status.dbValue.equals(normalized)) {
                return status;
            }
        }
        throw new BusinessRuleException("INVALID_DELIVERY_STATUS", "Unsupported delivery status: " + rawValue);
    }
}
