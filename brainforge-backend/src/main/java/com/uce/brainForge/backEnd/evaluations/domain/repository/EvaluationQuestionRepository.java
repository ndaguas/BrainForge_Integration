package com.uce.brainForge.backEnd.evaluations.domain.repository;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationQuestionRepository {
    EvaluationQuestion save(EvaluationQuestion question);

    Optional<EvaluationQuestion> findById(UUID id);

    List<EvaluationQuestion> findByEvaluationIdAndRevision(UUID evaluationId, int revision);

    Optional<EvaluationQuestion> findByEvaluationIdAndRevisionAndOrderIndex(UUID evaluationId, int revision, int orderIndex);

    void deleteById(UUID id);
}
