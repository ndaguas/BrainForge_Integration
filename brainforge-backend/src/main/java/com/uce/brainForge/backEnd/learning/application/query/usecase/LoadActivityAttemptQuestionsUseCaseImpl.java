package com.uce.brainForge.backEnd.learning.application.query.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptQuestionsView;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityAttemptView;
import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.application.query.port.in.LoadActivityAttemptQuestionsUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningAccessCheckReadPort;
import com.uce.brainForge.backEnd.learning.application.query.port.out.LearningReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Transactional(readOnly = true)
public class LoadActivityAttemptQuestionsUseCaseImpl implements LoadActivityAttemptQuestionsUseCase {

    private final LearningReadPort learningReadPort;
    private final LearningAccessCheckReadPort accessCheckReadPort;

    public LoadActivityAttemptQuestionsUseCaseImpl(LearningReadPort learningReadPort,
                                                   LearningAccessCheckReadPort accessCheckReadPort) {
        this.learningReadPort = learningReadPort;
        this.accessCheckReadPort = accessCheckReadPort;
    }

    @Override
    public ActivityAttemptQuestionsView execute(UUID attemptId, UUID studentId) {
        ActivityAttemptView attempt = learningReadPort.findActivityAttemptById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_ATTEMPT_NOT_FOUND",
                        "Activity attempt not found: " + attemptId));
        if (!attempt.studentId().equals(studentId)) {
            throw new ForbiddenException("ATTEMPT_FORBIDDEN", "You can only load questions for your own attempt");
        }
        ActivityView activity = learningReadPort.findActivityById(attempt.activityId())
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND",
                        "Activity not found: " + attempt.activityId()));
        if (!accessCheckReadPort.isModuleEnabledForStudent(activity.moduleId(), studentId)) {
            throw new ForbiddenException("MODULE_ACCESS_DENIED", "You do not have active access to this module");
        }

        Map<String, Object> savedAnswers = new LinkedHashMap<>();
        if (attempt.progressData() != null && attempt.progressData().get("answers") instanceof Map<?, ?> map) {
            map.forEach((k, v) -> {
                if (k != null) {
                    savedAnswers.put(k.toString(), v);
                }
            });
        }

        return new ActivityAttemptQuestionsView(
                attempt.id(),
                activity.id(),
                activity.title(),
                activity.instructions(),
                activity.durationMinutes(),
                LearningQuerySupport.sanitizeQuestions(activity.questions()),
                Map.copyOf(savedAnswers)
        );
    }
}
