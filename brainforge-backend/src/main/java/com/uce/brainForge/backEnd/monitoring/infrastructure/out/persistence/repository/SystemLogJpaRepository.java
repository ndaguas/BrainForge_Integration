package com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.entity.SystemLogEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface SystemLogJpaRepository extends JpaRepository<SystemLogEntity, UUID> {

    @Query("""
            SELECT l FROM SystemLogEntity l
            WHERE (:level IS NULL OR l.level = :level)
              AND (:category IS NULL OR l.category = :category)
              AND (:actorUserId IS NULL OR l.actorUserId = :actorUserId)
              AND (:pattern IS NULL OR LOWER(l.action) LIKE :pattern
                   OR LOWER(l.message) LIKE :pattern
                   OR LOWER(COALESCE(l.resourceType, '')) LIKE :pattern)
              AND (:fromDate IS NULL OR l.createdAt >= :fromDate)
              AND (:toDate IS NULL OR l.createdAt <= :toDate)
            ORDER BY l.createdAt DESC
            """)
    Page<SystemLogEntity> findFiltered(@Param("level") String level,
                                       @Param("category") String category,
                                       @Param("actorUserId") UUID actorUserId,
                                       @Param("pattern") String pattern,
                                       @Param("fromDate") OffsetDateTime fromDate,
                                       @Param("toDate") OffsetDateTime toDate,
                                       Pageable pageable);

    @Query("SELECT l FROM SystemLogEntity l ORDER BY l.createdAt DESC")
    List<SystemLogEntity> findLatest(Pageable pageable);
}
