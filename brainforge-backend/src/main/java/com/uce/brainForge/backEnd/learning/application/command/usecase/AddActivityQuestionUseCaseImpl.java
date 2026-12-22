package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.port.in.AddActivityQuestionUseCase;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public class AddActivityQuestionUseCaseImpl implements AddActivityQuestionUseCase {

    private final ActivityRepository activityRepository;

    public AddActivityQuestionUseCaseImpl(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    @Override
    @Transactional
    public Activity execute(UUID activityId, Map<String, Object> question) {
        Activity existing = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND", "Activity not found: " + activityId));
        Map<String, Object> normalized = question != null ? new LinkedHashMap<>(question) : new LinkedHashMap<>();
        normalized.putIfAbsent("questionKey", "q_" + (existing.getQuestions().size() + 1));
        return activityRepository.save(existing.addQuestion(normalized));
    }
}
