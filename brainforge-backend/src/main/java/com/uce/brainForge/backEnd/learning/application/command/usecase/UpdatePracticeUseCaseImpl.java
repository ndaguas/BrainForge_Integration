package com.uce.brainForge.backEnd.learning.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.learning.application.command.dto.UpdatePracticeCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpdatePracticeUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.out.LearningExternalReferencePort;
import com.uce.brainForge.backEnd.learning.domain.model.Practice;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdatePracticeUseCaseImpl implements UpdatePracticeUseCase {

    private final PracticeRepository practiceRepository;
    private final LearningExternalReferencePort externalRefPort;

    public UpdatePracticeUseCaseImpl(PracticeRepository practiceRepository,
                                     LearningExternalReferencePort externalRefPort) {
        this.practiceRepository = practiceRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public Practice execute(UpdatePracticeCommand command) {
        Practice existing = practiceRepository.findById(command.practiceId())
                .orElseThrow(() -> new ResourceNotFoundException("PRACTICE_NOT_FOUND", "Practice not found: " + command.practiceId()));
        if (command.aiModelId() != null && !externalRefPort.aiModelExists(command.aiModelId())) {
            throw new ResourceNotFoundException("AI_MODEL_NOT_FOUND", "AI model not found: " + command.aiModelId());
        }
        Practice updated = existing.updateDetails(
                command.title(), command.description(), command.practiceType(), command.aiModelId(),
                command.instructions(), command.content(), command.orderIndex(), command.active()
        );
        practiceRepository.findByModuleIdAndOrderIndex(updated.getModuleId(), updated.getOrderIndex())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ResourceConflictException("PRACTICE_ORDER_EXISTS",
                            "A practice with orderIndex " + updated.getOrderIndex() + " already exists in this module");
                });
        return practiceRepository.save(updated);
    }
}
