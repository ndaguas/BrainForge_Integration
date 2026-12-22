package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.learning.application.command.dto.SubmitActivityAttemptCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.SubmitActivityAttemptUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

public class SubmitActivityAttemptUseCaseImpl implements SubmitActivityAttemptUseCase {

    private final ActivityRepository activityRepository;
    private final ActivityAttemptRepository activityAttemptRepository;
    private final UserProgressRepository userProgressRepository;
    private final LearningExternalReferencePort externalRefPort;

    public SubmitActivityAttemptUseCaseImpl(ActivityRepository activityRepository,
                                            ActivityAttemptRepository activityAttemptRepository,
                                            UserProgressRepository userProgressRepository,
                                            LearningExternalReferencePort externalRefPort) {
        this.activityRepository = activityRepository;
        this.activityAttemptRepository = activityAttemptRepository;
        this.userProgressRepository = userProgressRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public ActivityAttempt execute(SubmitActivityAttemptCommand command) {
        Activity activity = LearningCommandSupport.validateStudentCanAttempt(
                activityRepository, externalRefPort, command.activityId(), command.studentId());

        ActivityAttempt pending = resolvePendingAttempt(command);
        Map<String, Object> mergedData = mergeProgressData(pending != null ? pending.getProgressData() : null, command.progressData());

        BigDecimal resolvedScore = command.score();
        int resolvedCorrect = command.correctCount() != null ? command.correctCount() : 0;
        int resolvedTotal = command.totalCount() != null ? command.totalCount() : 0;

        // Auto-grade server-side upon final submission when score is not explicitly supplied
        if (resolvedScore == null && !activity.getQuestions().isEmpty()) {
            var summary = LearningCommandSupport.autoGradeActivity(activity.getQuestions(), mergedData);
            resolvedScore = summary.score();
            resolvedCorrect = summary.correctCount();
            resolvedTotal = summary.totalCount();
            mergedData.put("questionGrades", summary.questionGrades());
        }

        ActivityAttempt saved;
        if (pending != null) {
            saved = activityAttemptRepository.save(
                    pending.complete(mergedData, resolvedScore, resolvedCorrect, resolvedTotal)
            );
        } else {
            LearningCommandSupport.ensureWithinMaxAttempts(activityAttemptRepository, activity, command.studentId());
            int nextAttemptNumber = activityAttemptRepository.findMaxAttemptNumber(
                    command.activityId(), command.studentId()) + 1;
            ActivityAttempt completed = ActivityAttempt.createCompleted(
                    command.activityId(), command.studentId(), nextAttemptNumber,
                    activity.getMaxAttempts(), mergedData, resolvedScore, resolvedCorrect, resolvedTotal
            );
            saved = activityAttemptRepository.save(completed);
        }

        LearningCommandSupport.markProgressCompleted(userProgressRepository, command.studentId(), command.activityId());
        return saved;
    }

    private ActivityAttempt resolvePendingAttempt(SubmitActivityAttemptCommand command) {
        if (command.attemptId() != null) {
            ActivityAttempt pending = activityAttemptRepository.findById(command.attemptId())
                    .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_ATTEMPT_NOT_FOUND",
                            "Activity attempt not found: " + command.attemptId()));
            if (!pending.getStudentId().equals(command.studentId()) || !pending.getActivityId().equals(command.activityId())) {
                throw new ForbiddenException("ATTEMPT_FORBIDDEN", "Attempt does not belong to this student or activity");
            }
            return pending;
        }
        return activityAttemptRepository.findPendingByActivityIdAndStudentId(
                command.activityId(), command.studentId()).orElse(null);
    }

    private Map<String, Object> mergeProgressData(Map<String, Object> existing, Map<String, Object> incoming) {
        Map<String, Object> merged = CollectionUtils.mutableMap(existing);
        if (incoming != null && !incoming.isEmpty()) {
            merged.putAll(incoming);
        }
        return merged;
    }
}
