package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteEvaluationAttemptUseCaseImpl implements DeleteEvaluationAttemptUseCase {

    private final EvaluationAttemptRepository attemptRepository;

    public DeleteEvaluationAttemptUseCaseImpl(EvaluationAttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    @Override
    @Transactional
    public void execute(UUID attemptId) {
        if (attemptRepository.findById(attemptId).isEmpty()) {
            throw new ResourceNotFoundException("EVALUATION_ATTEMPT_NOT_FOUND",
                    "Evaluation attempt not found: " + attemptId);
        }
        attemptRepository.deleteById(attemptId);
    }
}
