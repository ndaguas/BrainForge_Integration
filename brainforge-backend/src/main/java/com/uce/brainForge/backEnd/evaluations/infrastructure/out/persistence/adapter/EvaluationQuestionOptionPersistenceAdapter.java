package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.mapper.EvaluationsPersistenceMapper;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationQuestionOptionJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class EvaluationQuestionOptionPersistenceAdapter implements EvaluationQuestionOptionRepository {

    private final EvaluationQuestionOptionJpaRepository jpaRepository;

    public EvaluationQuestionOptionPersistenceAdapter(EvaluationQuestionOptionJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public EvaluationQuestionOption save(EvaluationQuestionOption option) {
        return EvaluationsPersistenceMapper.toDomain(jpaRepository.save(EvaluationsPersistenceMapper.toEntity(option)));
    }

    @Override
    public List<EvaluationQuestionOption> saveAll(List<EvaluationQuestionOption> options) {
        var entities = options.stream().map(EvaluationsPersistenceMapper::toEntity).toList();
        return jpaRepository.saveAll(entities).stream().map(EvaluationsPersistenceMapper::toDomain).toList();
    }

    @Override
    public Optional<EvaluationQuestionOption> findById(UUID id) {
        return jpaRepository.findById(id).map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public List<EvaluationQuestionOption> findByQuestionId(UUID questionId) {
        return jpaRepository.findByQuestionIdOrderByOrderIndexAsc(questionId)
                .stream().map(EvaluationsPersistenceMapper::toDomain).toList();
    }

    @Override
    public List<EvaluationQuestionOption> findByQuestionIdIn(Collection<UUID> questionIds) {
        if (questionIds == null || questionIds.isEmpty()) {
            return List.of();
        }
        return jpaRepository.findByQuestionIdInOrderByOrderIndexAsc(questionIds)
                .stream().map(EvaluationsPersistenceMapper::toDomain).toList();
    }

    @Override
    public Optional<EvaluationQuestionOption> findByQuestionIdAndOptionKey(UUID questionId, String optionKey) {
        return jpaRepository.findByQuestionIdAndOptionKey(questionId, optionKey)
                .map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public Optional<EvaluationQuestionOption> findByQuestionIdAndOrderIndex(UUID questionId, int orderIndex) {
        return jpaRepository.findByQuestionIdAndOrderIndex(questionId, orderIndex)
                .map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
