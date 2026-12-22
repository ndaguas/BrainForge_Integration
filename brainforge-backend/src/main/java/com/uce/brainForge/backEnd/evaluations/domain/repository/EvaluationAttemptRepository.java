package com.uce.brainForge.backEnd.evaluations.domain.repository;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;

import java.util.Optional;
import java.util.UUID;

public interface EvaluationAttemptRepository {
    EvaluationAttempt save(EvaluationAttempt attempt);

    Optional<EvaluationAttempt> findById(UUID id);

    Optional<EvaluationAttempt> findPendingByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId);

    long countByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId);

    int findMaxAttemptNumber(UUID evaluationId, UUID studentId);

    void deleteById(UUID id);
}
