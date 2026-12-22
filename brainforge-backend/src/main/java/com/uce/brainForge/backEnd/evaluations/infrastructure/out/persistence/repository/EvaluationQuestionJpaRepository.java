package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationQuestionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EvaluationQuestionJpaRepository extends JpaRepository<EvaluationQuestionEntity, UUID> {
    List<EvaluationQuestionEntity> findByEvaluationIdAndRevisionOrderByOrderIndexAsc(UUID evaluationId, int revision);

    Optional<EvaluationQuestionEntity> findByEvaluationIdAndRevisionAndOrderIndex(UUID evaluationId, int revision, int orderIndex);
}
