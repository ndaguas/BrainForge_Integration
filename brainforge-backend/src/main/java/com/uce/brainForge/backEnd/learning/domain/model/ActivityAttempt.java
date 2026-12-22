package com.uce.brainForge.backEnd.learning.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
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
public class ActivityAttempt {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final UUID id;
    private final UUID activityId;
    private final UUID studentId;
    private final int attemptNumber;
    private final Map<String, Object> progressData;
    private final DeliveryStatus deliveryStatus;
    private final int maxAttempts;
    private final BigDecimal score;
    private final int correctCount;
    private final int totalCount;
    private final OffsetDateTime startedAt;
    private final OffsetDateTime completedAt;
    private final OffsetDateTime updatedAt;

    public static ActivityAttempt startPending(UUID activityId, UUID studentId, int attemptNumber, int maxAttempts) {
        if (activityId == null || studentId == null) {
            throw new BusinessRuleException("INVALID_ACTIVITY_ATTEMPT", "activityId and studentId are required");
        }
        if (attemptNumber <= 0) {
            throw new BusinessRuleException("INVALID_ATTEMPT_NUMBER", "attemptNumber must be > 0");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return ActivityAttempt.builder()
                .id(null)
                .activityId(activityId)
                .studentId(studentId)
                .attemptNumber(attemptNumber)
                .progressData(CollectionUtils.mutableMap(null))
                .deliveryStatus(DeliveryStatus.PENDING)
                .maxAttempts(Math.max(0, maxAttempts))
                .score(null)
                .correctCount(0)
                .totalCount(0)
                .startedAt(now)
                .completedAt(null)
                .updatedAt(now)
                .build();
    }

    public static ActivityAttempt createCompleted(UUID activityId,
                                                  UUID studentId,
                                                  int attemptNumber,
                                                  int maxAttempts,
                                                  Map<String, Object> progressData,
                                                  BigDecimal score,
                                                  int correctCount,
                                                  int totalCount) {
        ActivityAttempt started = startPending(activityId, studentId, attemptNumber, maxAttempts);
        return started.complete(progressData, score, correctCount, totalCount);
    }

    public ActivityAttempt complete(Map<String, Object> submittedData,
                                    BigDecimal score,
                                    int correctCount,
                                    int totalCount) {
        if (this.deliveryStatus.isTerminal()) {
            throw new BusinessRuleException("ATTEMPT_ALREADY_COMPLETED", "Activity attempt is already completed");
        }
        validateScoresAndCounts(score, correctCount, totalCount);
        BigDecimal normalizedScore = score != null ? score.setScale(2, RoundingMode.HALF_UP) : null;
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime safeCompletedAt = (startedAt != null && now.isBefore(startedAt)) ? startedAt : now;
        return this.toBuilder()
                .progressData(CollectionUtils.mutableMap(submittedData))
                .deliveryStatus(DeliveryStatus.COMPLETED)
                .score(normalizedScore)
                .correctCount(correctCount)
                .totalCount(totalCount)
                .completedAt(safeCompletedAt)
                .updatedAt(now)
                .build();
    }

    @SuppressWarnings("unchecked")
    public ActivityAttempt selectAnswer(String questionKey, Object answer) {
        if (this.deliveryStatus.isTerminal()) {
            throw new BusinessRuleException("ATTEMPT_ALREADY_COMPLETED", "Cannot modify answers after submission");
        }
        if (questionKey == null || questionKey.isBlank()) {
            throw new BusinessRuleException("QUESTION_KEY_REQUIRED", "questionKey must not be blank");
        }
        Map<String, Object> nextData = CollectionUtils.mutableMap(this.progressData);
        Map<String, Object> answers = new java.util.LinkedHashMap<>();
        if (nextData.get("answers") instanceof Map<?, ?> existing) {
            existing.forEach((k, v) -> {
                if (k != null) {
                    answers.put(k.toString(), v);
                }
            });
        }
        answers.put(questionKey.trim(), answer);
        nextData.put("answers", answers);
        return this.toBuilder()
                .progressData(nextData)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public ActivityAttempt gradeAfterSubmission(BigDecimal score,
                                                int correctCount,
                                                int totalCount,
                                                Map<String, Object> updatedProgressData) {
        if (!this.deliveryStatus.isTerminal()) {
            throw new BusinessRuleException("ATTEMPT_NOT_SUBMITTED",
                    "Questions can only be graded after the student submits the attempt");
        }
        validateScoresAndCounts(score, correctCount, totalCount);
        BigDecimal normalizedScore = score != null ? score.setScale(2, RoundingMode.HALF_UP) : null;
        return this.toBuilder()
                .progressData(updatedProgressData != null
                        ? CollectionUtils.mutableMap(updatedProgressData)
                        : CollectionUtils.mutableMap(this.progressData))
                .deliveryStatus(DeliveryStatus.GRADED)
                .score(normalizedScore)
                .correctCount(correctCount)
                .totalCount(totalCount)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Map<String, Object> getProgressData() {
        return CollectionUtils.unmodifiableMap(progressData);
    }

    private static void validateScoresAndCounts(BigDecimal score, int correctCount, int totalCount) {
        if (correctCount < 0 || totalCount < 0) {
            throw new BusinessRuleException("INVALID_COUNTS", "correctCount and totalCount must be >= 0");
        }
        if (correctCount > totalCount) {
            throw new BusinessRuleException("INVALID_COUNTS", "correctCount must be <= totalCount");
        }
        if (score != null && (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(HUNDRED) > 0)) {
            throw new BusinessRuleException("INVALID_SCORE", "score must be between 0 and 100");
        }
    }
}
