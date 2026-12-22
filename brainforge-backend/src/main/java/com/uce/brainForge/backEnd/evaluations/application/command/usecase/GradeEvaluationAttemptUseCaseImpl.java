package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.GradeEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

public class GradeEvaluationAttemptUseCaseImpl implements GradeEvaluationAttemptUseCase {

    private final EvaluationAttemptRepository attemptRepository;

    public GradeEvaluationAttemptUseCaseImpl(EvaluationAttemptRepository attemptRepository) {
        this.attemptRepository = attemptRepository;
    }

    @Override
    @Transactional
    public EvaluationAttempt execute(UUID attemptId, BigDecimal score, Integer correctCount, Integer totalCount) {
        EvaluationAttempt existing = attemptRepository.findById(attemptId)
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_ATTEMPT_NOT_FOUND",
                        "Evaluation attempt not found: " + attemptId));
        return attemptRepository.save(existing.gradeByTeacher(score, correctCount, totalCount));
    }
}
