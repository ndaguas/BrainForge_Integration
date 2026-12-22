package com.uce.brainForge.backEnd.identity.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum OtpPurpose {
    EMAIL_VERIFICATION("EMAIL_VERIFICATION"),
    PASSWORD_RESET("PASSWORD_RESET");

    private final String dbValue;

    OtpPurpose(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static OtpPurpose fromDbValue(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new BusinessRuleException("INVALID_OTP_PURPOSE", "OTP purpose must not be blank");
        }
        String normalized = rawValue.trim().toUpperCase(Locale.ROOT);
        for (OtpPurpose purpose : values()) {
            if (purpose.dbValue.equals(normalized)) {
                return purpose;
            }
        }
        throw new BusinessRuleException("INVALID_OTP_PURPOSE", "Unsupported OTP purpose: " + rawValue);
    }
}
