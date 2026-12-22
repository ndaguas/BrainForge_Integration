package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record ActivityAttemptResponse(
        UUID id,
        UUID activityId,
        UUID studentId,
        int attemptNumber,
        Map<String, Object> progressData,
        String deliveryStatus,
        int maxAttempts,
        BigDecimal score,
        int correctCount,
        int totalCount,
        OffsetDateTime startedAt,
        OffsetDateTime completedAt,
        OffsetDateTime updatedAt
) {
    public static ActivityAttemptResponse fromDomain(ActivityAttempt d) {
        return new ActivityAttemptResponse(
                d.getId(), d.getActivityId(), d.getStudentId(), d.getAttemptNumber(),
                d.getProgressData(), d.getDeliveryStatus().toDbValue(), d.getMaxAttempts(),
                d.getScore(), d.getCorrectCount(), d.getTotalCount(),
                d.getStartedAt(), d.getCompletedAt(), d.getUpdatedAt()
        );
    }

    public static ActivityAttemptResponse fromView(ActivityAttemptView v) {
        return new ActivityAttemptResponse(
                v.id(), v.activityId(), v.studentId(), v.attemptNumber(),
                v.progressData(), v.deliveryStatus().toDbValue(), v.maxAttempts(),
                v.score(), v.correctCount(), v.totalCount(),
                v.startedAt(), v.completedAt(), v.updatedAt()
        );
    }
}
