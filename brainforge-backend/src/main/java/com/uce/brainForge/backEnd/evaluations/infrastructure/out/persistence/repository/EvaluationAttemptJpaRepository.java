package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAttemptEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EvaluationAttemptJpaRepository extends JpaRepository<EvaluationAttemptEntity, UUID> {
    Optional<EvaluationAttemptEntity> findByEvaluationIdAndStudentIdAndEstadoEntrega(
            UUID evaluationId, UUID studentId, String estadoEntrega);

    long countByEvaluationIdAndStudentId(UUID evaluationId, UUID studentId);

    @Query("SELECT COALESCE(MAX(a.attemptNumber), 0) FROM EvaluationAttemptEntity a WHERE a.evaluationId = :evaluationId AND a.studentId = :studentId")
    int findMaxAttemptNumber(@Param("evaluationId") UUID evaluationId, @Param("studentId") UUID studentId);

    List<EvaluationAttemptEntity> findByEvaluationIdOrderByStartedAtDesc(UUID evaluationId);

    List<EvaluationAttemptEntity> findByEvaluationIdAndStudentIdOrderByAttemptNumberAsc(UUID evaluationId, UUID studentId);

    @Query(value = """
            SELECT ea.* FROM brainforge.evaluation_attempts ea
            JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
            JOIN brainforge.course_modules cm ON cm.id = e.module_id
            WHERE (:evaluationId IS NULL OR ea.evaluation_id = :evaluationId)
              AND (:courseId IS NULL OR cm.course_id = :courseId)
              AND (:studentId IS NULL OR ea.student_id = :studentId)
              AND (:status IS NULL OR ea.estado_entrega = :status)
            ORDER BY COALESCE(ea.completed_at, ea.started_at) DESC
            """,
            countQuery = """
            SELECT COUNT(*) FROM brainforge.evaluation_attempts ea
            JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
            JOIN brainforge.course_modules cm ON cm.id = e.module_id
            WHERE (:evaluationId IS NULL OR ea.evaluation_id = :evaluationId)
              AND (:courseId IS NULL OR cm.course_id = :courseId)
              AND (:studentId IS NULL OR ea.student_id = :studentId)
              AND (:status IS NULL OR ea.estado_entrega = :status)
            """,
            nativeQuery = true)
    Page<EvaluationAttemptEntity> findFiltered(@Param("evaluationId") UUID evaluationId,
                                               @Param("courseId") UUID courseId,
                                               @Param("studentId") UUID studentId,
                                               @Param("status") String status,
                                               Pageable pageable);
}
