package com.uce.brainForge.backEnd.evaluations.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class EvaluationAttempt {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final UUID id;
    private final UUID evaluationId;
    private final UUID studentId;
    private final int attemptNumber;
    private final Map<String, Object> answers;
    private final List<Map<String, Object>> questionSnapshot;
    private final BigDecimal score;
    private final int correctCount;
    private final int totalCount;
    private final DeliveryStatus deliveryStatus;
    private final Integer timeSpentSeconds;
    private final OffsetDateTime startedAt;
    private final OffsetDateTime deadlineAt;
    private final OffsetDateTime completedAt;

    public static EvaluationAttempt startPending(UUID evaluationId,
                                                 UUID studentId,
                                                 int attemptNumber,
                                                 Integer durationMinutes,
                                                 OffsetDateTime evaluationClosingDate,
                                                 List<Map<String, Object>> questionSnapshot) {
        if (evaluationId == null || studentId == null) {
            throw new BusinessRuleException("INVALID_EVALUATION_ATTEMPT", "evaluationId and studentId are required");
        }
        if (attemptNumber <= 0) {
            throw new BusinessRuleException("INVALID_ATTEMPT_NUMBER", "attemptNumber must be > 0");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime deadline = computeDeadline(now, durationMinutes, evaluationClosingDate);
        return EvaluationAttempt.builder()
                .id(null)
                .evaluationId(evaluationId)
                .studentId(studentId)
                .attemptNumber(attemptNumber)
                .answers(CollectionUtils.mutableMap(null))
                .questionSnapshot(CollectionUtils.mutableListOfMaps(questionSnapshot))
                .score(null)
                .correctCount(0)
                .totalCount(questionSnapshot != null ? questionSnapshot.size() : 0)
                .deliveryStatus(DeliveryStatus.PENDING)
                .timeSpentSeconds(null)
                .startedAt(now)
                .deadlineAt(deadline)
                .completedAt(null)
                .build();
    }

    public EvaluationAttempt selectAnswer(String questionKey, Object answer) {
        if (this.deliveryStatus.isTerminal()) {
            throw new BusinessRuleException("ATTEMPT_ALREADY_SUBMITTED", "Cannot modify answers after submission");
        }
        if (isPastDeadline()) {
            throw new BusinessRuleException("ATTEMPT_DEADLINE_EXCEEDED", "Evaluation attempt deadline has passed");
        }
        if (questionKey == null || questionKey.isBlank()) {
            throw new BusinessRuleException("QUESTION_KEY_REQUIRED", "questionKey must not be blank");
        }
        Map<String, Object> nextAnswers = CollectionUtils.mutableMap(this.answers);
        nextAnswers.put(questionKey.trim(), answer);
        return this.toBuilder()
                .answers(nextAnswers)
                .build();
    }

    public EvaluationAttempt submit(Map<String, Object> submittedAnswers,
                                    BigDecimal normalizedScore,
                                    int correctCount,
                                    int totalCount) {
        if (this.deliveryStatus.isTerminal()) {
            throw new BusinessRuleException("ATTEMPT_ALREADY_SUBMITTED", "Evaluation attempt has already been submitted");
        }
        validateScoresAndCounts(normalizedScore, correctCount, totalCount);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime safeCompleted = (startedAt != null && now.isBefore(startedAt)) ? startedAt : now;
        int spentSeconds = startedAt != null ? (int) Math.max(0L, Duration.between(startedAt, safeCompleted).getSeconds()) : 0;

        return this.toBuilder()
                .answers(CollectionUtils.mutableMap(submittedAnswers))
                .score(normalizedScore != null ? normalizedScore.setScale(2, RoundingMode.HALF_UP) : null)
                .correctCount(correctCount)
                .totalCount(totalCount)
                .deliveryStatus(DeliveryStatus.SUBMITTED)
                .timeSpentSeconds(spentSeconds)
                .completedAt(safeCompleted)
                .build();
    }

    public EvaluationAttempt gradeByTeacher(BigDecimal newScore,
                                            Integer newCorrectCount,
                                            Integer newTotalCount) {
        int resolvedCorrect = newCorrectCount != null ? newCorrectCount : this.correctCount;
        int resolvedTotal = newTotalCount != null ? newTotalCount : this.totalCount;
        validateScoresAndCounts(newScore, resolvedCorrect, resolvedTotal);
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        OffsetDateTime safeCompleted = this.completedAt != null ? this.completedAt
                : ((startedAt != null && now.isBefore(startedAt)) ? startedAt : now);
        return this.toBuilder()
                .score(newScore != null ? newScore.setScale(2, RoundingMode.HALF_UP) : this.score)
                .correctCount(resolvedCorrect)
                .totalCount(resolvedTotal)
                .deliveryStatus(DeliveryStatus.GRADED)
                .completedAt(safeCompleted)
                .build();
    }

    public boolean isPastDeadline() {
        return deadlineAt != null && OffsetDateTime.now(ZoneOffset.UTC).isAfter(deadlineAt);
    }

    public Map<String, Object> getAnswers() {
        return CollectionUtils.unmodifiableMap(answers);
    }

    public List<Map<String, Object>> getQuestionSnapshot() {
        return CollectionUtils.unmodifiableListOfMaps(questionSnapshot);
    }

    private static OffsetDateTime computeDeadline(OffsetDateTime startedAt,
                                                  Integer durationMinutes,
                                                  OffsetDateTime closingDate) {
        OffsetDateTime byDuration = (durationMinutes != null && durationMinutes > 0)
                ? startedAt.plusMinutes(durationMinutes)
                : null;
        if (byDuration != null && closingDate != null) {
            return byDuration.isBefore(closingDate) ? byDuration : closingDate;
        }
        return byDuration != null ? byDuration : closingDate;
    }

    private static void validateScoresAndCounts(BigDecimal score, int correctCount, int totalCount) {
        if (correctCount < 0 || totalCount < 0) {
            throw new BusinessRuleException("INVALID_COUNTS", "correctCount and totalCount must be >= 0");
        }
        if (correctCount > totalCount) {
            throw new BusinessRuleException("INVALID_COUNTS", "correctCount must be <= totalCount");
        }
        if (score != null && (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(HUNDRED) > 0)) {
            throw new BusinessRuleException("INVALID_SCORE", "score must be between 0.00 and 100.00");
        }
    }
}
