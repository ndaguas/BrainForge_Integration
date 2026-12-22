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
public class Institution {

    private final UUID id;
    private final String name;
    private final String code;
    private final String campus;
    private final String country;
    private final String city;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static Institution createNew(String name, String code, String campus, String country, String city) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return Institution.builder()
                .id(null)
                .name(validateRequired(name, "INSTITUTION_NAME", 200))
                .code(normalizeOptional(code, "INSTITUTION_CODE", 50))
                .campus(normalizeCampus(campus))
                .country(normalizeOptional(country, "INSTITUTION_COUNTRY", 100))
                .city(normalizeOptional(city, "INSTITUTION_CITY", 100))
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public Institution updateDetails(String name, String code, String campus, String country, String city) {
        return this.toBuilder()
                .name(validateRequired(name, "INSTITUTION_NAME", 200))
                .code(normalizeOptional(code, "INSTITUTION_CODE", 50))
                .campus(normalizeCampus(campus))
                .country(normalizeOptional(country, "INSTITUTION_COUNTRY", 100))
                .city(normalizeOptional(city, "INSTITUTION_CITY", 100))
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Institution changeStatus(boolean active) {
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

    private static String normalizeCampus(String campus) {
        if (campus == null) {
            return "";
        }
        String trimmed = campus.trim();
        if (trimmed.length() > 160) {
            throw new BusinessRuleException("INVALID_INSTITUTION_CAMPUS", "Campus must not exceed 160 characters");
        }
        return trimmed;
    }
}
