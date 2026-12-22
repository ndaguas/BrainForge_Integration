package com.uce.brainForge.backEnd.evaluations.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EvaluationQuestion {

    private final UUID id;
    private final UUID evaluationId;
    private final int revision;
    private final String questionKey;
    private final String prompt;
    private final BigDecimal points;
    private final int orderIndex;
    private final Map<String, Object> metadata;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static EvaluationQuestion createNew(UUID evaluationId,
                                               int revision,
                                               String questionKey,
                                               String prompt,
                                               BigDecimal points,
                                               Integer orderIndex,
                                               Map<String, Object> metadata) {
        if (evaluationId == null) {
            throw new BusinessRuleException("EVALUATION_ID_REQUIRED", "evaluationId is required");
        }
        if (revision <= 0) {
            throw new BusinessRuleException("INVALID_REVISION", "revision must be > 0");
        }
        int resolvedOrder = orderIndex != null ? orderIndex : 0;
        if (resolvedOrder < 0) {
            throw new BusinessRuleException("INVALID_ORDER_INDEX", "orderIndex must be >= 0");
        }
        BigDecimal resolvedPoints = validatePoints(points != null ? points : BigDecimal.ONE);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return EvaluationQuestion.builder()
                .id(null)
                .evaluationId(evaluationId)
                .revision(revision)
                .questionKey(normalizeOptionalKey(questionKey))
                .prompt(validatePrompt(prompt))
                .points(resolvedPoints)
                .orderIndex(resolvedOrder)
                .metadata(CollectionUtils.mutableMap(metadata))
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public EvaluationQuestion updateDetails(String questionKey,
                                            String prompt,
                                            BigDecimal points,
                                            Integer orderIndex,
                                            Map<String, Object> metadata) {
        int resolvedOrder = orderIndex != null ? orderIndex : this.orderIndex;
        if (resolvedOrder < 0) {
            throw new BusinessRuleException("INVALID_ORDER_INDEX", "orderIndex must be >= 0");
        }
        BigDecimal resolvedPoints = points != null ? validatePoints(points) : this.points;
        return this.toBuilder()
                .questionKey(questionKey != null ? normalizeOptionalKey(questionKey) : this.questionKey)
                .prompt(prompt != null ? validatePrompt(prompt) : this.prompt)
                .points(resolvedPoints)
                .orderIndex(resolvedOrder)
                .metadata(metadata != null
                        ? CollectionUtils.mutableMap(metadata)
                        : CollectionUtils.mutableMap(this.metadata))
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Map<String, Object> getMetadata() {
        return CollectionUtils.unmodifiableMap(metadata);
    }

    private static BigDecimal validatePoints(BigDecimal points) {
        if (points.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("INVALID_QUESTION_POINTS", "Question points must be > 0");
        }
        return points.setScale(2, RoundingMode.HALF_UP);
    }

    private static String validatePrompt(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            throw new BusinessRuleException("INVALID_QUESTION_PROMPT", "Question prompt must not be blank");
        }
        return prompt.trim();
    }

    private static String normalizeOptionalKey(String key) {
        if (key == null || key.isBlank()) {
            return null;
        }
        String trimmed = key.trim();
        if (trimmed.length() > 100) {
            throw new BusinessRuleException("INVALID_QUESTION_KEY", "questionKey must not exceed 100 characters");
        }
        return trimmed;
    }
}
