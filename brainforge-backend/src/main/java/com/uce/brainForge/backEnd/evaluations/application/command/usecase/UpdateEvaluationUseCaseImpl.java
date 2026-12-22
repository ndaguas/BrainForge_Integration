package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.UpdateEvaluationCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateEvaluationUseCaseImpl implements UpdateEvaluationUseCase {

    private final EvaluationRepository evaluationRepository;

    public UpdateEvaluationUseCaseImpl(EvaluationRepository evaluationRepository) {
        this.evaluationRepository = evaluationRepository;
    }

    @Override
    @Transactional
    public Evaluation execute(UpdateEvaluationCommand command) {
        Evaluation existing = evaluationRepository.findById(command.evaluationId())
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_NOT_FOUND",
                        "Evaluation not found: " + command.evaluationId()));
        Evaluation updated = existing.updateDetails(
                command.title(), command.instructions(), command.questions(), command.passingScore(),
                command.lockLabels(), command.active(), command.maxAttempts(), command.durationMinutes(),
                command.code(), command.accessCode(), command.requireAccessCode(), command.pinCode(),
                command.closingDate()
        );
        if (updated.getCode() != null) {
            evaluationRepository.findByCode(updated.getCode())
                    .filter(other -> !other.getId().equals(existing.getId()))
                    .ifPresent(other -> {
                        throw new ResourceConflictException("EVALUATION_CODE_EXISTS",
                                "Evaluation code already exists: " + updated.getCode());
                    });
        }
        return evaluationRepository.save(updated);
    }
}
