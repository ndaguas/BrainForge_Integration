package com.uce.brainForge.backEnd.courses.domain.model;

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
public class CourseModule {

    private final UUID id;
    private final UUID courseId;
    private final String moduleKey;
    private final String title;
    private final String description;
    private final int orderIndex;
    private final String disponibilidadTecnica;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static CourseModule createNew(UUID courseId,
                                         String moduleKey,
                                         String title,
                                         String description,
                                         Integer orderIndex,
                                         String disponibilidadTecnica) {
        if (courseId == null) {
            throw new BusinessRuleException("COURSE_ID_REQUIRED", "courseId is required");
        }
        int resolvedOrder = orderIndex != null ? orderIndex : 0;
        validateOrderIndex(resolvedOrder);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return CourseModule.builder()
                .id(null)
                .courseId(courseId)
                .moduleKey(normalizeOptional(moduleKey, "MODULE_KEY", 120))
                .title(validateRequired(title, "MODULE_TITLE", 200))
                .description(description)
                .orderIndex(resolvedOrder)
                .disponibilidadTecnica(validateDisponibilidad(disponibilidadTecnica))
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public CourseModule updateDetails(String moduleKey,
                                      String title,
                                      String description,
                                      Integer orderIndex,
                                      String disponibilidadTecnica,
                                      Boolean active) {
        int resolvedOrder = orderIndex != null ? orderIndex : this.orderIndex;
        validateOrderIndex(resolvedOrder);
        return this.toBuilder()
                .moduleKey(normalizeOptional(moduleKey, "MODULE_KEY", 120))
                .title(validateRequired(title, "MODULE_TITLE", 200))
                .description(description)
                .orderIndex(resolvedOrder)
                .disponibilidadTecnica(disponibilidadTecnica != null
                        ? validateDisponibilidad(disponibilidadTecnica)
                        : this.disponibilidadTecnica)
                .active(active != null ? active : this.active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    private static void validateOrderIndex(int orderIndex) {
        if (orderIndex < 0) {
            throw new BusinessRuleException("INVALID_ORDER_INDEX", "orderIndex must be >= 0");
        }
    }

    private static String validateDisponibilidad(String value) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() > 100) {
            throw new BusinessRuleException("INVALID_DISPONIBILIDAD_TECNICA",
                    "disponibilidadTecnica must not exceed 100 characters");
        }
        return trimmed;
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
