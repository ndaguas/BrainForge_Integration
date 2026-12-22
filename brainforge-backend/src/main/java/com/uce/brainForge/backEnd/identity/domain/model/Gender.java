package com.uce.brainForge.backEnd.identity.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum Gender {
    MASCULINO("masculino"),
    FEMENINO("femenino"),
    OTRO("otro"),
    PREFIERO_NO_DECIR("prefiero_no_decir");

    private final String dbValue;

    Gender(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static Gender fromDbValue(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return null;
        }
        String normalized = rawValue.trim().toLowerCase(Locale.ROOT);
        for (Gender gender : values()) {
            if (gender.dbValue.equals(normalized) || gender.name().equalsIgnoreCase(normalized)) {
                return gender;
            }
        }
        throw new BusinessRuleException("INVALID_GENDER",
                "Unsupported gender: " + rawValue + ". Allowed: masculino, femenino, otro, prefiero_no_decir");
    }
}
