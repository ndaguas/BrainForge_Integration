package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.ActivityAttemptEntity;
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
public interface ActivityAttemptJpaRepository extends JpaRepository<ActivityAttemptEntity, UUID> {
    Optional<ActivityAttemptEntity> findByActivityIdAndStudentIdAndEstadoEntrega(
            UUID activityId, UUID studentId, String estadoEntrega);

    long countByActivityIdAndStudentId(UUID activityId, UUID studentId);

    @Query("SELECT COALESCE(MAX(a.attemptNumber), 0) FROM ActivityAttemptEntity a WHERE a.activityId = :activityId AND a.studentId = :studentId")
    int findMaxAttemptNumber(@Param("activityId") UUID activityId, @Param("studentId") UUID studentId);

    List<ActivityAttemptEntity> findByActivityIdOrderByStartedAtDesc(UUID activityId);

    List<ActivityAttemptEntity> findByActivityIdAndStudentIdOrderByAttemptNumberAsc(UUID activityId, UUID studentId);

    @Query(value = """
            SELECT aa.* FROM brainforge.activities_attempts aa
            JOIN brainforge.activities a ON a.id = aa.activity_id
            JOIN brainforge.course_modules cm ON cm.id = a.module_id
            WHERE (:activityId IS NULL OR aa.activity_id = :activityId)
              AND (:courseId IS NULL OR cm.course_id = :courseId)
              AND (:studentId IS NULL OR aa.student_id = :studentId)
              AND (:status IS NULL OR aa.estado_entrega = :status)
            ORDER BY COALESCE(aa.completed_at, aa.started_at) DESC
            """,
            countQuery = """
            SELECT COUNT(*) FROM brainforge.activities_attempts aa
            JOIN brainforge.activities a ON a.id = aa.activity_id
            JOIN brainforge.course_modules cm ON cm.id = a.module_id
            WHERE (:activityId IS NULL OR aa.activity_id = :activityId)
              AND (:courseId IS NULL OR cm.course_id = :courseId)
              AND (:studentId IS NULL OR aa.student_id = :studentId)
              AND (:status IS NULL OR aa.estado_entrega = :status)
            """,
            nativeQuery = true)
    Page<ActivityAttemptEntity> findFiltered(@Param("activityId") UUID activityId,
                                             @Param("courseId") UUID courseId,
                                             @Param("studentId") UUID studentId,
                                             @Param("status") String status,
                                             Pageable pageable);
}
