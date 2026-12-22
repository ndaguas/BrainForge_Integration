package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.learning.application.command.dto.GradeActivityQuestionCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.GradeActivityQuestionUseCase;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GradeActivityQuestionUseCaseImpl implements GradeActivityQuestionUseCase {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final ActivityAttemptRepository attemptRepository;
    private final ActivityRepository activityRepository;

    public GradeActivityQuestionUseCaseImpl(ActivityAttemptRepository attemptRepository,
                                            ActivityRepository activityRepository) {
        this.attemptRepository = attemptRepository;
        this.activityRepository = activityRepository;
    }

    @Override
    @Transactional
    @SuppressWarnings("unchecked")
    public ActivityAttempt execute(GradeActivityQuestionCommand command) {
        ActivityAttempt attempt = attemptRepository.findById(command.attemptId())
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_ATTEMPT_NOT_FOUND",
                        "Activity attempt not found: " + command.attemptId()));
        if (!attempt.getDeliveryStatus().isTerminal()) {
            throw new BusinessRuleException("ATTEMPT_NOT_SUBMITTED",
                    "Questions can only be graded after the activity attempt has been submitted");
        }
        if (command.questionKey() == null || command.questionKey().isBlank()) {
            throw new BusinessRuleException("QUESTION_KEY_REQUIRED", "questionKey is required");
        }
        Activity activity = activityRepository.findById(attempt.getActivityId())
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND",
                        "Activity not found: " + attempt.getActivityId()));

        Map<String, Object> progressData = CollectionUtils.mutableMap(attempt.getProgressData());
        Map<String, Object> grades = new LinkedHashMap<>();
        if (progressData.get("questionGrades") instanceof Map<?, ?> existingGrades) {
            existingGrades.forEach((k, v) -> {
                if (k != null) {
                    grades.put(k.toString(), v);
                }
            });
        }

        Map<String, Object> entry = new LinkedHashMap<>();
        entry.put("correct", Boolean.TRUE.equals(command.correct()));
        if (command.earnedPoints() != null) {
            entry.put("earnedPoints", command.earnedPoints());
        }
        if (command.feedback() != null) {
            entry.put("feedback", command.feedback());
        }
        grades.put(command.questionKey().trim(), entry);
        progressData.put("questionGrades", grades);

        List<Map<String, Object>> questions = activity.getQuestions();
        int totalCount = Math.max(questions.size(), grades.size());
        int correctCount = 0;
        BigDecimal totalPossible = BigDecimal.ZERO;
        BigDecimal totalEarned = BigDecimal.ZERO;

        if (!questions.isEmpty()) {
            for (int i = 0; i < questions.size(); i++) {
                Map<String, Object> q = questions.get(i);
                String key = LearningCommandSupport.extractQuestionKey(q, i);
                BigDecimal maxPts = LearningCommandSupport.extractPoints(q);
                totalPossible = totalPossible.add(maxPts);

                Object gradeObj = grades.get(key);
                if (gradeObj instanceof Map<?, ?> gMap) {
                    boolean isCorrect = Boolean.TRUE.equals(gMap.get("correct"));
                    if (isCorrect) {
                        correctCount++;
                    }
                    BigDecimal earned = gMap.get("earnedPoints") != null
                            ? LearningCommandSupport.parseDecimal(gMap.get("earnedPoints"), isCorrect ? maxPts : BigDecimal.ZERO)
                            : (isCorrect ? maxPts : BigDecimal.ZERO);
                    totalEarned = totalEarned.add(earned.min(maxPts).max(BigDecimal.ZERO));
                }
            }
        } else {
            for (Object gradeObj : grades.values()) {
                totalPossible = totalPossible.add(BigDecimal.ONE);
                if (gradeObj instanceof Map<?, ?> gMap && Boolean.TRUE.equals(gMap.get("correct"))) {
                    correctCount++;
                    totalEarned = totalEarned.add(BigDecimal.ONE);
                }
            }
        }

        BigDecimal score = totalPossible.compareTo(BigDecimal.ZERO) > 0
                ? totalEarned.multiply(HUNDRED).divide(totalPossible, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        if (score.compareTo(HUNDRED) > 0) {
            score = HUNDRED.setScale(2, RoundingMode.HALF_UP);
        }

        return attemptRepository.save(attempt.gradeAfterSubmission(score, correctCount, totalCount, progressData));
    }
}
