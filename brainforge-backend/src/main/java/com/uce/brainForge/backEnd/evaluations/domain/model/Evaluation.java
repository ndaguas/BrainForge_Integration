package com.uce.brainForge.backEnd.evaluations.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Evaluation {

    private static final BigDecimal DEFAULT_PASSING_SCORE = BigDecimal.valueOf(60.00).setScale(2, RoundingMode.HALF_UP);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final UUID id;
    private final UUID moduleId;
    private final String title;
    private final String instructions;
    private final List<Map<String, Object>> questions;
    private final BigDecimal passingScore;
    private final boolean lockLabels;
    private final UUID createdByUserId;
    private final boolean active;
    private final int maxAttempts;
    private final Integer durationMinutes;
    private final int revision;
    private final String code;
    private final String accessCode;
    private final boolean requireAccessCode;
    private final String pinCode;
    private final OffsetDateTime closingDate;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static Evaluation createNew(UUID moduleId,
                                       String title,
                                       String instructions,
                                       List<Map<String, Object>> questions,
                                       BigDecimal passingScore,
                                       Boolean lockLabels,
                                       UUID createdByUserId,
                                       Integer maxAttempts,
                                       Integer durationMinutes,
                                       String code,
                                       String accessCode,
                                       Boolean requireAccessCode,
                                       String pinCode,
                                       OffsetDateTime closingDate) {
        if (moduleId == null) {
            throw new BusinessRuleException("MODULE_ID_REQUIRED", "moduleId is required");
        }
        if (createdByUserId == null) {
            throw new BusinessRuleException("CREATOR_REQUIRED", "createdByUserId is required");
        }
        BigDecimal resolvedPassing = validatePassingScore(passingScore != null ? passingScore : DEFAULT_PASSING_SCORE);
        int resolvedMaxAttempts = maxAttempts != null ? maxAttempts : 1;
        validateLimits(resolvedMaxAttempts, durationMinutes);

        boolean resolvedRequireCode = Boolean.TRUE.equals(requireAccessCode);
        String normalizedAccessCode = normalizeOptional(accessCode, "ACCESS_CODE", 100);
        if (resolvedRequireCode && normalizedAccessCode == null) {
            throw new BusinessRuleException("ACCESS_CODE_REQUIRED", "accessCode is required when requireAccessCode is true");
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return Evaluation.builder()
                .id(null)
                .moduleId(moduleId)
                .title(validateTitle(title))
                .instructions(instructions)
                .questions(CollectionUtils.mutableListOfMaps(questions))
                .passingScore(resolvedPassing)
                .lockLabels(Boolean.TRUE.equals(lockLabels))
                .createdByUserId(createdByUserId)
                .active(true)
                .maxAttempts(resolvedMaxAttempts)
                .durationMinutes(durationMinutes)
                .revision(1)
                .code(normalizeOptional(code, "EVALUATION_CODE", 50))
                .accessCode(normalizedAccessCode)
                .requireAccessCode(resolvedRequireCode)
                .pinCode(normalizeOptional(pinCode, "PIN_CODE", 50))
                .closingDate(closingDate)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public Evaluation updateDetails(String title,
                                    String instructions,
                                    List<Map<String, Object>> questions,
                                    BigDecimal passingScore,
                                    Boolean lockLabels,
                                    Boolean active,
                                    Integer maxAttempts,
                                    Integer durationMinutes,
                                    String code,
                                    String accessCode,
                                    Boolean requireAccessCode,
                                    String pinCode,
                                    OffsetDateTime closingDate) {
        BigDecimal resolvedPassing = passingScore != null ? validatePassingScore(passingScore) : this.passingScore;
        int resolvedMaxAttempts = maxAttempts != null ? maxAttempts : this.maxAttempts;
        Integer resolvedDuration = durationMinutes != null ? durationMinutes : this.durationMinutes;
        validateLimits(resolvedMaxAttempts, resolvedDuration);

        boolean resolvedRequireCode = requireAccessCode != null ? requireAccessCode : this.requireAccessCode;
        String resolvedAccessCode = accessCode != null ? normalizeOptional(accessCode, "ACCESS_CODE", 100) : this.accessCode;
        if (resolvedRequireCode && resolvedAccessCode == null) {
            throw new BusinessRuleException("ACCESS_CODE_REQUIRED", "accessCode is required when requireAccessCode is true");
        }

        boolean questionsReplaced = questions != null;
        return this.toBuilder()
                .title(title != null ? validateTitle(title) : this.title)
                .instructions(instructions != null ? instructions : this.instructions)
                .questions(questionsReplaced
                        ? CollectionUtils.mutableListOfMaps(questions)
                        : CollectionUtils.mutableListOfMaps(this.questions))
                .passingScore(resolvedPassing)
                .lockLabels(lockLabels != null ? lockLabels : this.lockLabels)
                .active(active != null ? active : this.active)
                .maxAttempts(resolvedMaxAttempts)
                .durationMinutes(resolvedDuration)
                .revision(questionsReplaced ? this.revision + 1 : this.revision)
                .code(code != null ? normalizeOptional(code, "EVALUATION_CODE", 50) : this.code)
                .accessCode(resolvedAccessCode)
                .requireAccessCode(resolvedRequireCode)
                .pinCode(pinCode != null ? normalizeOptional(pinCode, "PIN_CODE", 50) : this.pinCode)
                .closingDate(closingDate != null ? closingDate : this.closingDate)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Evaluation replaceQuestions(List<Map<String, Object>> newQuestions) {
        return this.toBuilder()
                .questions(CollectionUtils.mutableListOfMaps(newQuestions))
                .revision(this.revision + 1)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public boolean isClosed() {
        return closingDate != null && OffsetDateTime.now(ZoneOffset.UTC).isAfter(closingDate);
    }

    public boolean matchesAccessCode(String candidate) {
        if (!requireAccessCode) {
            return true;
        }
        return accessCode != null && candidate != null && accessCode.equals(candidate.trim());
    }

    public boolean matchesPinCode(String candidate) {
        if (pinCode == null || pinCode.isBlank()) {
            return true;
        }
        return candidate != null && pinCode.equals(candidate.trim());
    }

    public List<Map<String, Object>> getQuestions() {
        return CollectionUtils.unmodifiableListOfMaps(questions);
    }

    private static String validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new BusinessRuleException("INVALID_EVALUATION_TITLE", "title must not be blank");
        }
        String trimmed = title.trim();
        if (trimmed.length() > 200) {
            throw new BusinessRuleException("INVALID_EVALUATION_TITLE", "title must not exceed 200 characters");
        }
        return trimmed;
    }

    private static BigDecimal validatePassingScore(BigDecimal score) {
        if (score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(HUNDRED) > 0) {
            throw new BusinessRuleException("INVALID_PASSING_SCORE", "passingScore must be between 0 and 100");
        }
        return score.setScale(2, RoundingMode.HALF_UP);
    }

    private static void validateLimits(int maxAttempts, Integer durationMinutes) {
        if (maxAttempts < 0) {
            throw new BusinessRuleException("INVALID_MAX_ATTEMPTS", "maxAttempts must be >= 0");
        }
        if (durationMinutes != null && durationMinutes <= 0) {
            throw new BusinessRuleException("INVALID_DURATION", "durationMinutes must be > 0 when specified");
        }
    }

    private static String normalizeOptional(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessRuleException("INVALID_" + field, field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }
}
