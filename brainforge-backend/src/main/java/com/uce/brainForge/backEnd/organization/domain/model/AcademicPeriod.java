package com.uce.brainForge.backEnd.organization.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AcademicPeriod {

    private final UUID id;
    private final UUID institutionId;
    private final String code;
    private final String name;
    private final LocalDate startDate;
    private final LocalDate endDate;
    private final boolean visible;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static AcademicPeriod createNew(UUID institutionId,
                                           String code,
                                           String name,
                                           LocalDate startDate,
                                           LocalDate endDate,
                                           Boolean visible) {
        validateDates(startDate, endDate);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return AcademicPeriod.builder()
                .id(null)
                .institutionId(institutionId)
                .code(validateRequired(code, "ACADEMIC_PERIOD_CODE", 50))
                .name(validateRequired(name, "ACADEMIC_PERIOD_NAME", 150))
                .startDate(startDate)
                .endDate(endDate)
                .visible(visible == null || visible)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public AcademicPeriod updateDetails(UUID institutionId,
                                        String code,
                                        String name,
                                        LocalDate startDate,
                                        LocalDate endDate,
                                        Boolean visible,
                                        Boolean active) {
        validateDates(startDate, endDate);
        return this.toBuilder()
                .institutionId(institutionId)
                .code(validateRequired(code, "ACADEMIC_PERIOD_CODE", 50))
                .name(validateRequired(name, "ACADEMIC_PERIOD_NAME", 150))
                .startDate(startDate)
                .endDate(endDate)
                .visible(visible != null ? visible : this.visible)
                .active(active != null ? active : this.active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public AcademicPeriod changeFlags(Boolean visible, Boolean active) {
        return this.toBuilder()
                .visible(visible != null ? visible : this.visible)
                .active(active != null ? active : this.active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    private static void validateDates(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new BusinessRuleException("INVALID_PERIOD_DATES", "startDate and endDate are required");
        }
        if (endDate.isBefore(startDate)) {
            throw new BusinessRuleException("INVALID_PERIOD_DATES", "endDate must be on or after startDate");
        }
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
}
