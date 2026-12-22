package com.uce.brainForge.backEnd.learning.domain.model;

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
public class UserProgress {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final UUID id;
    private final UUID studentId;
    private final UUID activityId;
    private final ProgressStatus status;
    private final BigDecimal progressPct;
    private final OffsetDateTime lastAccessedAt;
    private final OffsetDateTime completedAt;
    private final OffsetDateTime updatedAt;

    public static UserProgress createNew(UUID studentId, UUID activityId, BigDecimal progressPct, ProgressStatus status) {
        if (studentId == null || activityId == null) {
            throw new BusinessRuleException("INVALID_USER_PROGRESS", "studentId and activityId are required");
        }
        BigDecimal validatedPct = validatePercentage(progressPct != null ? progressPct : BigDecimal.ZERO);
        ProgressStatus resolvedStatus = resolveStatus(status, validatedPct);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return UserProgress.builder()
                .id(null)
                .studentId(studentId)
                .activityId(activityId)
                .status(resolvedStatus)
                .progressPct(resolvedStatus == ProgressStatus.COMPLETED ? HUNDRED.setScale(2, RoundingMode.HALF_UP) : validatedPct)
                .lastAccessedAt(now)
                .completedAt(resolvedStatus == ProgressStatus.COMPLETED ? now : null)
                .updatedAt(now)
                .build();
    }

    public UserProgress updateProgress(BigDecimal newPct, ProgressStatus requestedStatus) {
        BigDecimal validatedPct = validatePercentage(newPct != null ? newPct : this.progressPct);
        ProgressStatus resolvedStatus = resolveStatus(requestedStatus, validatedPct);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime nextCompletedAt = resolvedStatus == ProgressStatus.COMPLETED
                ? (this.completedAt != null ? this.completedAt : now)
                : null;
        return this.toBuilder()
                .status(resolvedStatus)
                .progressPct(resolvedStatus == ProgressStatus.COMPLETED ? HUNDRED.setScale(2, RoundingMode.HALF_UP) : validatedPct)
                .lastAccessedAt(now)
                .completedAt(nextCompletedAt)
                .updatedAt(now)
                .build();
    }

    private static BigDecimal validatePercentage(BigDecimal value) {
        if (value == null || value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(HUNDRED) > 0) {
            throw new BusinessRuleException("INVALID_PROGRESS_PCT", "progressPct must be between 0.00 and 100.00");
        }
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static ProgressStatus resolveStatus(ProgressStatus explicit, BigDecimal pct) {
        if (explicit != null) {
            return explicit;
        }
        if (pct.compareTo(HUNDRED) >= 0) {
            return ProgressStatus.COMPLETED;
        }
        if (pct.compareTo(BigDecimal.ZERO) > 0) {
            return ProgressStatus.IN_PROGRESS;
        }
        return ProgressStatus.NOT_STARTED;
    }
}
