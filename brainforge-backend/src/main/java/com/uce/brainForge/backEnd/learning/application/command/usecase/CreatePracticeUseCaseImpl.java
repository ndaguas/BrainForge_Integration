package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.dto.CreatePracticeCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.CreatePracticeUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.domain.model.Practice;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeRepository;
import org.springframework.transaction.annotation.Transactional;

public class CreatePracticeUseCaseImpl implements CreatePracticeUseCase {

    private final PracticeRepository practiceRepository;
    private final LearningExternalReferencePort externalRefPort;

    public CreatePracticeUseCaseImpl(PracticeRepository practiceRepository,
                                     LearningExternalReferencePort externalRefPort) {
        this.practiceRepository = practiceRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public Practice execute(CreatePracticeCommand command) {
        if (!externalRefPort.moduleExists(command.moduleId())) {
            throw new ResourceNotFoundException("COURSE_MODULE_NOT_FOUND", "Course module not found: " + command.moduleId());
        }
        if (command.aiModelId() != null && !externalRefPort.aiModelExists(command.aiModelId())) {
            throw new ResourceNotFoundException("AI_MODEL_NOT_FOUND", "AI model not found: " + command.aiModelId());
        }
        Practice candidate = Practice.createNew(
                command.moduleId(), command.title(), command.description(), command.practiceType(),
                command.aiModelId(), command.instructions(), command.content(), command.orderIndex()
        );
        practiceRepository.findByModuleIdAndOrderIndex(candidate.getModuleId(), candidate.getOrderIndex())
                .ifPresent(existing -> {
                    throw new ResourceConflictException("PRACTICE_ORDER_EXISTS",
                            "A practice with orderIndex " + candidate.getOrderIndex() + " already exists in this module");
                });
        return practiceRepository.save(candidate);
    }
}
