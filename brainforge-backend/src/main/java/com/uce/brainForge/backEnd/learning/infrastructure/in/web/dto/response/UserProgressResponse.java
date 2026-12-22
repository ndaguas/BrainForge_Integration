package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.learning.application.query.dto.UserProgressView;
import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UserProgressResponse(
        UUID id,
        UUID studentId,
        UUID activityId,
        String status,
        BigDecimal progressPct,
        OffsetDateTime lastAccessedAt,
        OffsetDateTime completedAt,
        OffsetDateTime updatedAt
) {
    public static UserProgressResponse fromDomain(UserProgress d) {
        return new UserProgressResponse(
                d.getId(), d.getStudentId(), d.getActivityId(), d.getStatus().toDbValue(),
                d.getProgressPct(), d.getLastAccessedAt(), d.getCompletedAt(), d.getUpdatedAt()
        );
    }

    public static UserProgressResponse fromView(UserProgressView v) {
        return new UserProgressResponse(
                v.id(), v.studentId(), v.activityId(), v.status(),
                v.progressPct(), v.lastAccessedAt(), v.completedAt(), v.updatedAt()
        );
    }
}
