package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.port.in.ImportActivityQuestionsUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.ActivityFileParserPort;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class ImportActivityQuestionsUseCaseImpl implements ImportActivityQuestionsUseCase {

    private final ActivityRepository activityRepository;
    private final ActivityFileParserPort fileParserPort;

    public ImportActivityQuestionsUseCaseImpl(ActivityRepository activityRepository,
                                              ActivityFileParserPort fileParserPort) {
        this.activityRepository = activityRepository;
        this.fileParserPort = fileParserPort;
    }

    @Override
    @Transactional
    public Activity execute(UUID activityId, InputStream content, String filename) {
        Activity existing = activityRepository.findById(activityId)
                .orElseThrow(() -> new ResourceNotFoundException("ACTIVITY_NOT_FOUND", "Activity not found: " + activityId));
        List<Map<String, Object>> parsed = fileParserPort.parseQuestions(content, filename);
        return activityRepository.save(existing.replaceQuestions(parsed));
    }
}
