package com.uce.brainForge.backEnd.evaluations.domain.model;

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
public class EvaluationAllowedStudent {

    private final UUID evaluationId;
    private final UUID studentId;
    private final OffsetDateTime joinedAt;

    public static EvaluationAllowedStudent create(UUID evaluationId, UUID studentId) {
        if (evaluationId == null || studentId == null) {
            throw new BusinessRuleException("INVALID_ALLOWED_STUDENT", "evaluationId and studentId are required");
        }
        return EvaluationAllowedStudent.builder()
                .evaluationId(evaluationId)
                .studentId(studentId)
                .joinedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }
}
