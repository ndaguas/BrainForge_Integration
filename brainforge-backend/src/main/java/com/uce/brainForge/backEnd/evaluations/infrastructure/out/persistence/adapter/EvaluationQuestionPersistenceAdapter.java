package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.mapper.EvaluationsPersistenceMapper;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationQuestionJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class EvaluationQuestionPersistenceAdapter implements EvaluationQuestionRepository {

    private final EvaluationQuestionJpaRepository jpaRepository;

    public EvaluationQuestionPersistenceAdapter(EvaluationQuestionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public EvaluationQuestion save(EvaluationQuestion question) {
        return EvaluationsPersistenceMapper.toDomain(jpaRepository.save(EvaluationsPersistenceMapper.toEntity(question)));
    }

    @Override
    public Optional<EvaluationQuestion> findById(UUID id) {
        return jpaRepository.findById(id).map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public List<EvaluationQuestion> findByEvaluationIdAndRevision(UUID evaluationId, int revision) {
        return jpaRepository.findByEvaluationIdAndRevisionOrderByOrderIndexAsc(evaluationId, revision)
                .stream().map(EvaluationsPersistenceMapper::toDomain).toList();
    }

    @Override
    public Optional<EvaluationQuestion> findByEvaluationIdAndRevisionAndOrderIndex(UUID evaluationId, int revision, int orderIndex) {
        return jpaRepository.findByEvaluationIdAndRevisionAndOrderIndex(evaluationId, revision, orderIndex)
                .map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
