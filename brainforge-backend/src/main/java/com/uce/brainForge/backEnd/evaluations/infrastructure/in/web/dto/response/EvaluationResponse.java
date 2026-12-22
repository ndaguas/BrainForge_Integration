package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record EvaluationResponse(
        UUID id,
        UUID moduleId,
        String title,
        String instructions,
        List<Map<String, Object>> questions,
        BigDecimal passingScore,
        boolean lockLabels,
        UUID createdByUserId,
        boolean active,
        int maxAttempts,
        Integer durationMinutes,
        int revision,
        String code,
        String accessCode,
        boolean requireAccessCode,
        String pinCode,
        OffsetDateTime closingDate,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static EvaluationResponse fromDomain(Evaluation d) {
        return new EvaluationResponse(
                d.getId(), d.getModuleId(), d.getTitle(), d.getInstructions(),
                d.getQuestions(), d.getPassingScore(), d.isLockLabels(), d.getCreatedByUserId(),
                d.isActive(), d.getMaxAttempts(), d.getDurationMinutes(), d.getRevision(),
                d.getCode(), d.getAccessCode(), d.isRequireAccessCode(), d.getPinCode(),
                d.getClosingDate(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static EvaluationResponse fromView(EvaluationView v) {
        return new EvaluationResponse(
                v.id(), v.moduleId(), v.title(), v.instructions(),
                v.questions(), v.passingScore(), v.lockLabels(), v.createdByUserId(),
                v.active(), v.maxAttempts(), v.durationMinutes(), v.revision(),
                v.code(), v.accessCode(), v.requireAccessCode(), v.pinCode(),
                v.closingDate(), v.createdAt(), v.updatedAt()
        );
    }
}
