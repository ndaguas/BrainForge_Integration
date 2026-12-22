package com.uce.brainForge.backEnd.courses.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CodeGenerator;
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
public class Course {

    private final UUID id;
    private final String title;
    private final String description;
    private final UUID academicPeriodId;
    private final UUID institutionId;
    private final UUID departmentId;
    private final UUID professorId;
    private final UUID createdByUserId;
    private final String paralelo;
    private final boolean active;
    private final String code;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static Course createNew(String title,
                                   String description,
                                   UUID academicPeriodId,
                                   UUID institutionId,
                                   UUID departmentId,
                                   UUID professorId,
                                   UUID createdByUserId,
                                   String paralelo,
                                   String code) {
        if (academicPeriodId == null) {
            throw new BusinessRuleException("ACADEMIC_PERIOD_REQUIRED", "academicPeriodId is required");
        }
        if (createdByUserId == null) {
            throw new BusinessRuleException("CREATOR_REQUIRED", "createdByUserId is required");
        }
        String resolvedCode = (code == null || code.isBlank())
                ? "CRS-" + CodeGenerator.generateAlphanumericCode(8)
                : validateRequired(code, "COURSE_CODE", 50);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return Course.builder()
                .id(null)
                .title(validateRequired(title, "COURSE_TITLE", 200))
                .description(description)
                .academicPeriodId(academicPeriodId)
                .institutionId(institutionId)
                .departmentId(departmentId)
                .professorId(professorId != null ? professorId : createdByUserId)
                .createdByUserId(createdByUserId)
                .paralelo(validateRequired(paralelo, "COURSE_PARALELO", 100))
                .active(true)
                .code(resolvedCode)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public Course updateDetails(String title,
                                String description,
                                UUID academicPeriodId,
                                UUID institutionId,
                                UUID departmentId,
                                UUID professorId,
                                String paralelo,
                                Boolean active) {
        UUID resolvedPeriod = academicPeriodId != null ? academicPeriodId : this.academicPeriodId;
        return this.toBuilder()
                .title(validateRequired(title, "COURSE_TITLE", 200))
                .description(description)
                .academicPeriodId(resolvedPeriod)
                .institutionId(institutionId)
                .departmentId(departmentId)
                .professorId(professorId)
                .paralelo(validateRequired(paralelo, "COURSE_PARALELO", 100))
                .active(active != null ? active : this.active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public boolean isManagedBy(UUID userId) {
        if (userId == null) {
            return false;
        }
        return userId.equals(this.createdByUserId) || userId.equals(this.professorId);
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
