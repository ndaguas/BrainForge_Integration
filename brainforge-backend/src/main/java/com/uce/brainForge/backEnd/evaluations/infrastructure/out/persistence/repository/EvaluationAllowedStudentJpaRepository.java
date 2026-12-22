package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAllowedStudentEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAllowedStudentId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EvaluationAllowedStudentJpaRepository
        extends JpaRepository<EvaluationAllowedStudentEntity, EvaluationAllowedStudentId> {

    @Query("SELECT e FROM EvaluationAllowedStudentEntity e WHERE e.id.evaluationId = :evaluationId ORDER BY e.joinedAt ASC")
    List<EvaluationAllowedStudentEntity> findByEvaluationId(@Param("evaluationId") UUID evaluationId);

    @Query("SELECT COUNT(e) FROM EvaluationAllowedStudentEntity e WHERE e.id.evaluationId = :evaluationId")
    long countByEvaluationId(@Param("evaluationId") UUID evaluationId);
}
