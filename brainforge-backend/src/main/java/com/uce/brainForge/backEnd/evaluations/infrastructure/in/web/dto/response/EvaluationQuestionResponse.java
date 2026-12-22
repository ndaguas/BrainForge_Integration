package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record EvaluationQuestionResponse(
        UUID id,
        UUID evaluationId,
        int revision,
        String questionKey,
        String prompt,
        BigDecimal points,
        int orderIndex,
        Map<String, Object> metadata,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static EvaluationQuestionResponse fromDomain(EvaluationQuestion d) {
        return new EvaluationQuestionResponse(
                d.getId(), d.getEvaluationId(), d.getRevision(), d.getQuestionKey(),
                d.getPrompt(), d.getPoints(), d.getOrderIndex(), d.getMetadata(),
                d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public record OptionResponse(
            UUID id,
            UUID questionId,
            String optionKey,
            String optionText,
            boolean correct,
            int orderIndex
    ) {
        public static OptionResponse fromDomain(EvaluationQuestionOption o) {
            return new OptionResponse(
                    o.getId(), o.getQuestionId(), o.getOptionKey(),
                    o.getOptionText(), o.isCorrect(), o.getOrderIndex()
            );
        }
    }
}
