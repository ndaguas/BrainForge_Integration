package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationQuestionOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EvaluationQuestionOptionJpaRepository extends JpaRepository<EvaluationQuestionOptionEntity, UUID> {
    List<EvaluationQuestionOptionEntity> findByQuestionIdOrderByOrderIndexAsc(UUID questionId);

    List<EvaluationQuestionOptionEntity> findByQuestionIdInOrderByOrderIndexAsc(Collection<UUID> questionIds);

    Optional<EvaluationQuestionOptionEntity> findByQuestionIdAndOptionKey(UUID questionId, String optionKey);

    Optional<EvaluationQuestionOptionEntity> findByQuestionIdAndOrderIndex(UUID questionId, int orderIndex);
}
