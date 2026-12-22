package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAllowedStudent;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAllowedStudentId;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.mapper.EvaluationsPersistenceMapper;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationAllowedStudentJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public class EvaluationAllowedStudentPersistenceAdapter implements EvaluationAllowedStudentRepository {

    private final EvaluationAllowedStudentJpaRepository jpaRepository;

    public EvaluationAllowedStudentPersistenceAdapter(EvaluationAllowedStudentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public EvaluationAllowedStudent save(EvaluationAllowedStudent allowedStudent) {
        return EvaluationsPersistenceMapper.toDomain(
                jpaRepository.save(EvaluationsPersistenceMapper.toEntity(allowedStudent)));
    }

    @Override
    public List<EvaluationAllowedStudent> saveAll(List<EvaluationAllowedStudent> allowedStudents) {
        var entities = allowedStudents.stream().map(EvaluationsPersistenceMapper::toEntity).toList();
        return jpaRepository.saveAll(entities).stream().map(EvaluationsPersistenceMapper::toDomain).toList();
    }

    @Override
    public boolean existsByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId) {
        return jpaRepository.existsById(new EvaluationAllowedStudentId(evaluationId, studentId));
    }

    @Override
    public long countByEvaluationId(UUID evaluationId) {
        return jpaRepository.countByEvaluationId(evaluationId);
    }

    @Override
    public void deleteByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId) {
        jpaRepository.deleteById(new EvaluationAllowedStudentId(evaluationId, studentId));
    }
}
