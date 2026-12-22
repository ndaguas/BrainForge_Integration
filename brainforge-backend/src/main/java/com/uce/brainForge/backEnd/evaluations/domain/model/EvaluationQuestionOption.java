package com.uce.brainForge.backEnd.evaluations.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EvaluationQuestionOption {

    private final UUID id;
    private final UUID questionId;
    private final String optionKey;
    private final String optionText;
    private final boolean correct;
    private final int orderIndex;

    public static EvaluationQuestionOption createNew(UUID questionId,
                                                     String optionKey,
                                                     String optionText,
                                                     boolean correct,
                                                     Integer orderIndex) {
        if (questionId == null) {
            throw new BusinessRuleException("QUESTION_ID_REQUIRED", "questionId is required");
        }
        int resolvedOrder = orderIndex != null ? orderIndex : 0;
        if (resolvedOrder < 0) {
            throw new BusinessRuleException("INVALID_ORDER_INDEX", "orderIndex must be >= 0");
        }
        return EvaluationQuestionOption.builder()
                .id(null)
                .questionId(questionId)
                .optionKey(validateOptionKey(optionKey))
                .optionText(validateOptionText(optionText))
                .correct(correct)
                .orderIndex(resolvedOrder)
                .build();
    }

    public EvaluationQuestionOption updateDetails(String optionKey,
                                                  String optionText,
                                                  Boolean correct,
                                                  Integer orderIndex) {
        int resolvedOrder = orderIndex != null ? orderIndex : this.orderIndex;
        if (resolvedOrder < 0) {
            throw new BusinessRuleException("INVALID_ORDER_INDEX", "orderIndex must be >= 0");
        }
        return this.toBuilder()
                .optionKey(optionKey != null ? validateOptionKey(optionKey) : this.optionKey)
                .optionText(optionText != null ? validateOptionText(optionText) : this.optionText)
                .correct(correct != null ? correct : this.correct)
                .orderIndex(resolvedOrder)
                .build();
    }

    private static String validateOptionKey(String key) {
        if (key == null || key.isBlank()) {
            throw new BusinessRuleException("INVALID_OPTION_KEY", "optionKey must not be blank");
        }
        String trimmed = key.trim();
        if (trimmed.length() > 100) {
            throw new BusinessRuleException("INVALID_OPTION_KEY", "optionKey must not exceed 100 characters");
        }
        return trimmed;
    }

    private static String validateOptionText(String text) {
        if (text == null || text.isBlank()) {
            throw new BusinessRuleException("INVALID_OPTION_TEXT", "optionText must not be blank");
        }
        return text.trim();
    }
}
