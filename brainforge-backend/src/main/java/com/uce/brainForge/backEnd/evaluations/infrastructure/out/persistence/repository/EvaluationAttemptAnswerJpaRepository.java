package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAttemptAnswerEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAttemptAnswerId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EvaluationAttemptAnswerJpaRepository
        extends JpaRepository<EvaluationAttemptAnswerEntity, EvaluationAttemptAnswerId> {

    @Query("SELECT a FROM EvaluationAttemptAnswerEntity a WHERE a.id.attemptId = :attemptId ORDER BY a.answeredAt ASC")
    List<EvaluationAttemptAnswerEntity> findByAttemptId(@Param("attemptId") UUID attemptId);
}
