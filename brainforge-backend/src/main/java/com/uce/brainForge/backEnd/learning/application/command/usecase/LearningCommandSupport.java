package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.model.ProgressStatus;
import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

final class LearningCommandSupport {

    private LearningCommandSupport() {
    }

    static Activity validateStudentCanAttempt(ActivityRepository activityRepository,
                                              LearningExternalReferencePort externalRefPort,
                                              UUID activityId,
                                              UUID studentId) {
        Activity activity = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND", "Activity not found: " + activityId));
        if (!activity.isActive()) {
            throw new BusinessRuleException("ACTIVITY_INACTIVE", "Activity is not active");
        }
        if (activity.isClosed()) {
            throw new BusinessRuleException("ACTIVITY_CLOSED", "Activity closing date has passed");
        }
        if (!externalRefPort.isModuleEnabledForStudent(activity.getModuleId(), studentId)) {
            throw new ForbiddenException("MODULE_ACCESS_DENIED", "You do not have active access to this module");
        }
        return activity;
    }

    static void ensureWithinMaxAttempts(ActivityAttemptRepository activityAttemptRepository,
                                        Activity activity,
                                        UUID studentId) {
        if (activity.getMaxAttempts() > 0) {
            long currentCount = activityAttemptRepository.countByActivityIdAndStudentId(activity.getId(), studentId);
            if (currentCount >= activity.getMaxAttempts()) {
                throw new BusinessRuleException("MAX_ATTEMPTS_REACHED",
                        "Maximum number of attempts (" + activity.getMaxAttempts() + ") reached");
            }
        }
    }

    static void markProgressInProgress(UserProgressRepository userProgressRepository, UUID studentId, UUID activityId) {
        UserProgress progress = userProgressRepository.findByStudentIdAndActivityId(studentId, activityId)
                .map(existing -> existing.getStatus() == ProgressStatus.COMPLETED
                        ? existing
                        : existing.updateProgress(existing.getProgressPct(), ProgressStatus.IN_PROGRESS))
                .orElseGet(() -> UserProgress.createNew(studentId, activityId, BigDecimal.ZERO, ProgressStatus.IN_PROGRESS));
        userProgressRepository.save(progress);
    }

    static void markProgressCompleted(UserProgressRepository userProgressRepository, UUID studentId, UUID activityId) {
        UserProgress progress = userProgressRepository.findByStudentIdAndActivityId(studentId, activityId)
                .map(existing -> existing.updateProgress(BigDecimal.valueOf(100), ProgressStatus.COMPLETED))
                .orElseGet(() -> UserProgress.createNew(studentId, activityId, BigDecimal.valueOf(100), ProgressStatus.COMPLETED));
        userProgressRepository.save(progress);
    }

    static String extractQuestionKey(Map<String, Object> q, int index) {
        Object key = q.get("questionKey");
        if (key == null) {
            key = q.get("id");
        }
        return key != null ? key.toString() : "q_" + (index + 1);
    }

    static BigDecimal extractPoints(Map<String, Object> q) {
        return parseDecimal(q.get("points"), BigDecimal.ONE);
    }

    static BigDecimal parseDecimal(Object raw, BigDecimal fallback) {
        if (raw instanceof BigDecimal bd) {
            return bd.compareTo(BigDecimal.ZERO) >= 0 ? bd : fallback;
        }
        if (raw instanceof Number num) {
            BigDecimal val = BigDecimal.valueOf(num.doubleValue());
            return val.compareTo(BigDecimal.ZERO) >= 0 ? val : fallback;
        }
        if (raw instanceof String s && !s.isBlank()) {
            try {
                BigDecimal val = new BigDecimal(s.trim());
                return val.compareTo(BigDecimal.ZERO) >= 0 ? val : fallback;
            } catch (NumberFormatException ignored) {
                return fallback;
            }
        }
        return fallback;
    }

    static Object extractExpectedAnswer(Map<String, Object> q) {
        Object direct = q.get("correctAnswer");
        if (direct != null) {
            return direct;
        }
        direct = q.get("correct_answer");
        if (direct != null) {
            return direct;
        }
        Object optionsObj = q.get("options");
        if (optionsObj instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map && Boolean.TRUE.equals(map.get("isCorrect"))) {
                    Object key = map.get("optionKey");
                    return key != null ? key : map.get("optionText");
                }
            }
        }
        return null;
    }

    record AutoGradeSummary(BigDecimal score, int correctCount, int totalCount, Map<String, Object> questionGrades) {
    }

    @SuppressWarnings("unchecked")
    static AutoGradeSummary autoGradeActivity(List<Map<String, Object>> questions, Map<String, Object> progressData) {
        Map<String, Object> answers = new LinkedHashMap<>();
        if (progressData != null) {
            if (progressData.get("answers") instanceof Map<?, ?> nested) {
                nested.forEach((k, v) -> {
                    if (k != null) {
                        answers.put(k.toString(), v);
                    }
                });
            } else {
                answers.putAll(progressData);
            }
        }

        BigDecimal totalPossible = BigDecimal.ZERO;
        BigDecimal earned = BigDecimal.ZERO;
        int correct = 0;
        Map<String, Object> grades = new LinkedHashMap<>();

        for (int i = 0; i < questions.size(); i++) {
            Map<String, Object> q = questions.get(i);
            String key = extractQuestionKey(q, i);
            BigDecimal pts = extractPoints(q);
            totalPossible = totalPossible.add(pts);

            Object studentAns = answers.get(key);
            Object expected = extractExpectedAnswer(q);
            boolean isCorrect = studentAns != null && expected != null
                    && studentAns.toString().trim().equalsIgnoreCase(expected.toString().trim());
            if (isCorrect) {
                correct++;
                earned = earned.add(pts);
            }
            Map<String, Object> gradeEntry = new LinkedHashMap<>();
            gradeEntry.put("correct", isCorrect);
            gradeEntry.put("earnedPoints", isCorrect ? pts : BigDecimal.ZERO);
            grades.put(key, gradeEntry);
        }

        BigDecimal score = totalPossible.compareTo(BigDecimal.ZERO) > 0
                ? earned.multiply(BigDecimal.valueOf(100)).divide(totalPossible, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        return new AutoGradeSummary(score, correct, questions.size(), grades);
    }
}
