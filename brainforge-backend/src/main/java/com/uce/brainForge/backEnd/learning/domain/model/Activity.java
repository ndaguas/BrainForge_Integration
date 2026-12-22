package com.uce.brainForge.backEnd.learning.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Activity {

    private final UUID id;
    private final UUID moduleId;
    private final String title;
    private final String instructions;
    private final List<Map<String, Object>> questions;
    private final int orderIndex;
    private final Integer durationMinutes;
    private final OffsetDateTime closingDate;
    private final int maxAttempts;
    private final boolean active;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static Activity createNew(UUID moduleId,
                                     String title,
                                     String instructions,
                                     List<Map<String, Object>> questions,
                                     Integer orderIndex,
                                     Integer durationMinutes,
                                     OffsetDateTime closingDate,
                                     Integer maxAttempts) {
        if (moduleId == null) {
            throw new BusinessRuleException("MODULE_ID_REQUIRED", "moduleId is required");
        }
        int resolvedOrder = orderIndex != null ? orderIndex : 0;
        int resolvedMaxAttempts = maxAttempts != null ? maxAttempts : 1;
        validateInvariants(resolvedOrder, durationMinutes, resolvedMaxAttempts);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return Activity.builder()
                .id(null)
                .moduleId(moduleId)
                .title(validateTitle(title))
                .instructions(instructions)
                .questions(CollectionUtils.mutableListOfMaps(questions))
                .orderIndex(resolvedOrder)
                .durationMinutes(durationMinutes)
                .closingDate(closingDate)
                .maxAttempts(resolvedMaxAttempts)
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public Activity updateDetails(String title,
                                  String instructions,
                                  List<Map<String, Object>> questions,
                                  Integer orderIndex,
                                  Integer durationMinutes,
                                  OffsetDateTime closingDate,
                                  Integer maxAttempts,
                                  Boolean active) {
        int resolvedOrder = orderIndex != null ? orderIndex : this.orderIndex;
        int resolvedMaxAttempts = maxAttempts != null ? maxAttempts : this.maxAttempts;
        validateInvariants(resolvedOrder, durationMinutes, resolvedMaxAttempts);
        return this.toBuilder()
                .title(validateTitle(title))
                .instructions(instructions)
                .questions(questions != null
                        ? CollectionUtils.mutableListOfMaps(questions)
                        : CollectionUtils.mutableListOfMaps(this.questions))
                .orderIndex(resolvedOrder)
                .durationMinutes(durationMinutes)
                .closingDate(closingDate)
                .maxAttempts(resolvedMaxAttempts)
                .active(active != null ? active : this.active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Activity addQuestion(Map<String, Object> question) {
        if (question == null || question.isEmpty()) {
            throw new BusinessRuleException("INVALID_QUESTION", "Question payload must not be empty");
        }
        List<Map<String, Object>> next = CollectionUtils.mutableListOfMaps(this.questions);
        next.add(CollectionUtils.mutableMap(question));
        return this.toBuilder()
                .questions(next)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Activity replaceQuestions(List<Map<String, Object>> newQuestions) {
        return this.toBuilder()
                .questions(CollectionUtils.mutableListOfMaps(newQuestions))
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public boolean isClosed() {
        return closingDate != null && OffsetDateTime.now(ZoneOffset.UTC).isAfter(closingDate);
    }

    public List<Map<String, Object>> getQuestions() {
        return CollectionUtils.unmodifiableListOfMaps(questions);
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BusinessRuleException("INVALID_ACTIVITY_TITLE", "title must not be blank");
        }
        String trimmed = title.trim();
        if (trimmed.length() > 200) {
            throw new BusinessRuleException("INVALID_ACTIVITY_TITLE", "title must not exceed 200 characters");
        }
        return trimmed;
    }

    private static void validateInvariants(int orderIndex, Integer durationMinutes, int maxAttempts) {
        if (orderIndex < 0) {
            throw new BusinessRuleException("INVALID_ORDER_INDEX", "orderIndex must be >= 0");
        }
        if (maxAttempts < 0) {
            throw new BusinessRuleException("INVALID_MAX_ATTEMPTS", "maxAttempts must be >= 0");
        }
        if (durationMinutes != null && durationMinutes <= 0) {
            throw new BusinessRuleException("INVALID_DURATION", "durationMinutes must be > 0 when provided");
        }
    }
}
