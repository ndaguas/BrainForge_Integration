package com.uce.brainForge.backEnd.learning.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Practice {

    private final UUID id;
    private final UUID moduleId;
    private final String title;
    private final String description;
    private final String practiceType;
    private final UUID aiModelId;
    private final String instructions;
    private final Map<String, Object> content;
    private final int orderIndex;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static Practice createNew(UUID moduleId,
                                     String title,
                                     String description,
                                     String practiceType,
                                     UUID aiModelId,
                                     String instructions,
                                     Map<String, Object> content,
                                     Integer orderIndex) {
        if (moduleId == null) {
            throw new BusinessRuleException("MODULE_ID_REQUIRED", "moduleId is required");
        }
        int resolvedOrder = orderIndex != null ? orderIndex : 0;
        if (resolvedOrder < 0) {
            throw new BusinessRuleException("INVALID_ORDER_INDEX", "orderIndex must be >= 0");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return Practice.builder()
                .id(null)
                .moduleId(moduleId)
                .title(validateRequired(title, "PRACTICE_TITLE", 200))
                .description(description)
                .practiceType(validatePracticeType(practiceType))
                .aiModelId(aiModelId)
                .instructions(instructions)
                .content(CollectionUtils.mutableMap(content))
                .orderIndex(resolvedOrder)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public Practice updateDetails(String title,
                                  String description,
                                  String practiceType,
                                  UUID aiModelId,
                                  String instructions,
                                  Map<String, Object> content,
                                  Integer orderIndex,
                                  Boolean active) {
        int resolvedOrder = orderIndex != null ? orderIndex : this.orderIndex;
        if (resolvedOrder < 0) {
            throw new BusinessRuleException("INVALID_ORDER_INDEX", "orderIndex must be >= 0");
        }
        return this.toBuilder()
                .title(validateRequired(title, "PRACTICE_TITLE", 200))
                .description(description)
                .practiceType(practiceType != null ? validatePracticeType(practiceType) : this.practiceType)
                .aiModelId(aiModelId)
                .instructions(instructions)
                .content(content != null
                        ? CollectionUtils.mutableMap(content)
                        : CollectionUtils.mutableMap(this.content))
                .orderIndex(resolvedOrder)
                .active(active != null ? active : this.active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Map<String, Object> getContent() {
        return CollectionUtils.unmodifiableMap(content);
    }

    private static String validatePracticeType(String practiceType) {
        if (practiceType == null || practiceType.isBlank()) {
            return "interactive";
        }
        String trimmed = practiceType.trim();
        if (trimmed.length() > 50) {
            throw new BusinessRuleException("INVALID_PRACTICE_TYPE", "practiceType must not exceed 50 characters");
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
}
