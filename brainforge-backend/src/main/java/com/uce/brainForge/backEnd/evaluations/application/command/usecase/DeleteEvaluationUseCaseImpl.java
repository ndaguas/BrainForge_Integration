package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteEvaluationUseCaseImpl implements DeleteEvaluationUseCase {

    private final EvaluationRepository evaluationRepository;

    public DeleteEvaluationUseCaseImpl(EvaluationRepository evaluationRepository) {
        this.evaluationRepository = evaluationRepository;
    }

    @Override
    @Transactional
    public void execute(UUID evaluationId) {
        if (!evaluationRepository.existsById(evaluationId)) {
            throw new ResourceNotFoundException("EVALUATION_NOT_FOUND", "Evaluation not found: " + evaluationId);
        }
        evaluationRepository.deleteById(evaluationId);
    }
}
