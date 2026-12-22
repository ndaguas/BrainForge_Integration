package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.mapper.EvaluationsPersistenceMapper;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationAttemptJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class EvaluationAttemptPersistenceAdapter implements EvaluationAttemptRepository {

    private final EvaluationAttemptJpaRepository jpaRepository;

    public EvaluationAttemptPersistenceAdapter(EvaluationAttemptJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public EvaluationAttempt save(EvaluationAttempt attempt) {
        return EvaluationsPersistenceMapper.toDomain(jpaRepository.save(EvaluationsPersistenceMapper.toEntity(attempt)));
    }

    @Override
    public Optional<EvaluationAttempt> findById(UUID id) {
        return jpaRepository.findById(id).map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public Optional<EvaluationAttempt> findPendingByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId) {
        return jpaRepository.findByEvaluationIdAndStudentIdAndEstadoEntrega(
                evaluationId, studentId, DeliveryStatus.PENDING.toDbValue())
                .map(EvaluationsPersistenceMapper::toDomain);
    }

    @Override
    public long countByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId) {
        return jpaRepository.countByEvaluationIdAndStudentId(evaluationId, studentId);
    }

    @Override
    public int findMaxAttemptNumber(UUID evaluationId, UUID studentId) {
        return jpaRepository.findMaxAttemptNumber(evaluationId, studentId);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
