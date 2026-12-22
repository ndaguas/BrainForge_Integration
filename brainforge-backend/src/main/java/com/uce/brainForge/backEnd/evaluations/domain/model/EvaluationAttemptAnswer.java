package com.uce.brainForge.backEnd.evaluations.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EvaluationAttemptAnswer {

    private final UUID attemptId;
    private final UUID questionId;
    private final UUID selectedOptionId;
    private final boolean correct;
    private final BigDecimal pointsEarned;
    private final OffsetDateTime answeredAt;

    public static EvaluationAttemptAnswer create(UUID attemptId,
                                                 UUID questionId,
                                                 UUID selectedOptionId,
                                                 boolean correct,
                                                 BigDecimal pointsEarned) {
        if (attemptId == null || questionId == null) {
            throw new BusinessRuleException("INVALID_ATTEMPT_ANSWER", "attemptId and questionId are required");
        }
        BigDecimal resolvedPoints = pointsEarned != null ? pointsEarned : BigDecimal.ZERO;
        if (resolvedPoints.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("INVALID_POINTS_EARNED", "pointsEarned must be >= 0");
        }
        return EvaluationAttemptAnswer.builder()
                .attemptId(attemptId)
                .questionId(questionId)
                .selectedOptionId(selectedOptionId)
                .correct(correct)
                .pointsEarned(resolvedPoints.setScale(2, RoundingMode.HALF_UP))
                .answeredAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }
}
