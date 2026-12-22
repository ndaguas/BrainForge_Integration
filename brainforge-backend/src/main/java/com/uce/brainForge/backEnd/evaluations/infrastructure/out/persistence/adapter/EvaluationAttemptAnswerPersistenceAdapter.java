package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttemptAnswer;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptAnswerRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.mapper.EvaluationsPersistenceMapper;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationAttemptAnswerJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class EvaluationAttemptAnswerPersistenceAdapter implements EvaluationAttemptAnswerRepository {

    private final EvaluationAttemptAnswerJpaRepository jpaRepository;

    public EvaluationAttemptAnswerPersistenceAdapter(EvaluationAttemptAnswerJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<EvaluationAttemptAnswer> saveAll(List<EvaluationAttemptAnswer> answers) {
        var entities = answers.stream().map(EvaluationsPersistenceMapper::toEntity).toList();
        return jpaRepository.saveAll(entities).stream().map(EvaluationsPersistenceMapper::toDomain).toList();
    }

    @Override
    public List<EvaluationAttemptAnswer> findByAttemptId(UUID attemptId) {
        return jpaRepository.findByAttemptId(attemptId).stream().map(EvaluationsPersistenceMapper::toDomain).toList();
    }
}
