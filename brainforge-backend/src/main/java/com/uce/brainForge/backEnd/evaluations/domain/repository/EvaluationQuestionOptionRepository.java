package com.uce.brainForge.backEnd.evaluations.domain.repository;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EvaluationQuestionOptionRepository {
    EvaluationQuestionOption save(EvaluationQuestionOption option);

    List<EvaluationQuestionOption> saveAll(List<EvaluationQuestionOption> options);

    Optional<EvaluationQuestionOption> findById(UUID id);

    List<EvaluationQuestionOption> findByQuestionId(UUID questionId);

    List<EvaluationQuestionOption> findByQuestionIdIn(Collection<UUID> questionIds);

    Optional<EvaluationQuestionOption> findByQuestionIdAndOptionKey(UUID questionId, String optionKey);

    Optional<EvaluationQuestionOption> findByQuestionIdAndOrderIndex(UUID questionId, int orderIndex);

    void deleteById(UUID id);
}
