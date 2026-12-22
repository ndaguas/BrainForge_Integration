package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.mapper.EvaluationsPersistenceMapper;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class EvaluationPersistenceAdapter implements EvaluationRepository {

    private final EvaluationJpaRepository jpaRepository;

    public EvaluationPersistenceAdapter(EvaluationJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Evaluation save(Evaluation evaluation) {
        return EvaluationsPersistenceMapper.toDomain(jpaRepository.save(EvaluationsPersistenceMapper.toEntity(evaluation)));
    }

    @Override
    public Optional<Evaluation> findById(UUID id) {
        return jpaRepository.findById(id).map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Evaluation> findByCode(String code) {
        return jpaRepository.findByCode(code).map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
