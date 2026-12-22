package com.uce.brainForge.backEnd.common.shared;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum UserRole {
    STUDENT("student"),
    PROFESSOR("professor"),
    ADMIN("admin");

    private final String dbValue;

    UserRole(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public String asAuthority() {
        return "ROLE_" + name();
    }

    public static UserRole fromDbValue(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new BusinessRuleException("INVALID_USER_ROLE", "User role must not be blank");
        }
        String normalized = rawValue.trim().toLowerCase(Locale.ROOT);
        if (normalized.startsWith("role_")) {
            normalized = normalized.substring(5);
        }
        for (UserRole role : values()) {
            if (role.dbValue.equals(normalized)) {
                return role;
            }
        }
        throw new BusinessRuleException("INVALID_USER_ROLE", "Unsupported user role: " + rawValue);
    }
}
