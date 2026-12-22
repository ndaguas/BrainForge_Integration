package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.ActivityEntity;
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
public interface ActivityJpaRepository extends JpaRepository<ActivityEntity, UUID> {
    Optional<ActivityEntity> findByModuleIdAndOrderIndex(UUID moduleId, int orderIndex);

    List<ActivityEntity> findByModuleIdOrderByOrderIndexAsc(UUID moduleId);

    @Query(value = """
            SELECT a.* FROM brainforge.activities a
            JOIN brainforge.course_modules cm ON cm.id = a.module_id
            WHERE (:moduleId IS NULL OR a.module_id = :moduleId)
              AND (:courseId IS NULL OR cm.course_id = :courseId)
              AND (:active IS NULL OR a.is_active = :active)
              AND (:pattern IS NULL OR LOWER(a.title) LIKE :pattern
                   OR LOWER(COALESCE(a.instructions, '')) LIKE :pattern)
            ORDER BY cm.order_index ASC, a.order_index ASC
            """,
            countQuery = """
            SELECT COUNT(*) FROM brainforge.activities a
            JOIN brainforge.course_modules cm ON cm.id = a.module_id
            WHERE (:moduleId IS NULL OR a.module_id = :moduleId)
              AND (:courseId IS NULL OR cm.course_id = :courseId)
              AND (:active IS NULL OR a.is_active = :active)
              AND (:pattern IS NULL OR LOWER(a.title) LIKE :pattern
                   OR LOWER(COALESCE(a.instructions, '')) LIKE :pattern)
            """,
            nativeQuery = true)
    Page<ActivityEntity> findFiltered(@Param("moduleId") UUID moduleId,
                                      @Param("courseId") UUID courseId,
                                      @Param("active") Boolean active,
                                      @Param("pattern") String pattern,
                                      Pageable pageable);
}
