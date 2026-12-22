package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationEntity;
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
public interface EvaluationJpaRepository extends JpaRepository<EvaluationEntity, UUID> {
    Optional<EvaluationEntity> findByCode(String code);

    List<EvaluationEntity> findByModuleIdOrderByCreatedAtDesc(UUID moduleId);

    @Query(value = """
            SELECT e.* FROM brainforge.evaluations e
            JOIN brainforge.course_modules cm ON cm.id = e.module_id
            WHERE (:moduleId IS NULL OR e.module_id = :moduleId)
              AND (:courseId IS NULL OR cm.course_id = :courseId)
              AND (:active IS NULL OR e.is_active = :active)
              AND (:pattern IS NULL OR LOWER(e.title) LIKE :pattern
                   OR LOWER(COALESCE(e.code, '')) LIKE :pattern
                   OR LOWER(COALESCE(e.instructions, '')) LIKE :pattern)
            ORDER BY e.created_at DESC
            """,
            countQuery = """
            SELECT COUNT(*) FROM brainforge.evaluations e
            JOIN brainforge.course_modules cm ON cm.id = e.module_id
            WHERE (:moduleId IS NULL OR e.module_id = :moduleId)
              AND (:courseId IS NULL OR cm.course_id = :courseId)
              AND (:active IS NULL OR e.is_active = :active)
              AND (:pattern IS NULL OR LOWER(e.title) LIKE :pattern
                   OR LOWER(COALESCE(e.code, '')) LIKE :pattern
                   OR LOWER(COALESCE(e.instructions, '')) LIKE :pattern)
            """,
            nativeQuery = true)
    Page<EvaluationEntity> findFiltered(@Param("moduleId") UUID moduleId,
                                        @Param("courseId") UUID courseId,
                                        @Param("active") Boolean active,
                                        @Param("pattern") String pattern,
                                        Pageable pageable);
}
