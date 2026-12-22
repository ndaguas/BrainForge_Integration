package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseModuleEntity;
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
public interface CourseModuleJpaRepository extends JpaRepository<CourseModuleEntity, UUID> {
    Optional<CourseModuleEntity> findByCourseIdAndOrderIndex(UUID courseId, int orderIndex);

    Optional<CourseModuleEntity> findByCourseIdAndModuleKey(UUID courseId, String moduleKey);

    List<CourseModuleEntity> findByCourseIdOrderByOrderIndexAsc(UUID courseId);

    long countByCourseId(UUID courseId);

    long countByCourseIdAndIsActiveTrue(UUID courseId);

    @Query("""
            SELECT m FROM CourseModuleEntity m
            WHERE (:courseId IS NULL OR m.courseId = :courseId)
              AND (:active IS NULL OR m.isActive = :active)
              AND (:pattern IS NULL OR LOWER(m.title) LIKE :pattern
                   OR LOWER(COALESCE(m.moduleKey, '')) LIKE :pattern
                   OR LOWER(COALESCE(m.description, '')) LIKE :pattern)
            ORDER BY m.courseId ASC, m.orderIndex ASC
            """)
    Page<CourseModuleEntity> findFiltered(@Param("courseId") UUID courseId,
                                          @Param("active") Boolean active,
                                          @Param("pattern") String pattern,
                                          Pageable pageable);
}
