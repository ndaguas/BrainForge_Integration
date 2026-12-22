package com.uce.brainForge.backEnd.organization.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Department {

    private final UUID id;
    private final UUID institutionId;
    private final String name;
    private final String code;
    private final String responsible;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static Department createNew(UUID institutionId, String name, String code, String responsible) {
        if (institutionId == null) {
            throw new BusinessRuleException("INVALID_DEPARTMENT", "institutionId is required");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return Department.builder()
                .id(null)
                .institutionId(institutionId)
                .name(validateRequired(name, "DEPARTMENT_NAME", 150))
                .code(normalizeOptional(code, "DEPARTMENT_CODE", 50))
                .responsible(normalizeOptional(responsible, "DEPARTMENT_RESPONSIBLE", 150))
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public Department updateDetails(UUID institutionId, String name, String code, String responsible) {
        if (institutionId == null) {
            throw new BusinessRuleException("INVALID_DEPARTMENT", "institutionId is required");
        }
        return this.toBuilder()
                .institutionId(institutionId)
                .name(validateRequired(name, "DEPARTMENT_NAME", 150))
                .code(normalizeOptional(code, "DEPARTMENT_CODE", 50))
                .responsible(normalizeOptional(responsible, "DEPARTMENT_RESPONSIBLE", 150))
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Department changeStatus(boolean active) {
        return this.toBuilder()
                .active(active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    private static String validateRequired(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException("INVALID_" + field, field + " must not be blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessRuleException("INVALID_" + field, field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }

    private static String normalizeOptional(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessRuleException("INVALID_" + field, field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }
}
