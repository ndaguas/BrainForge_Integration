package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.AcademicPeriodEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AcademicPeriodJpaRepository extends JpaRepository<AcademicPeriodEntity, UUID> {
    Optional<AcademicPeriodEntity> findByCode(String code);

    @Query("""
            SELECT p FROM AcademicPeriodEntity p
            WHERE (:institutionId IS NULL OR p.institutionId = :institutionId)
              AND (:activeOnly IS NULL OR :activeOnly = FALSE OR p.isActive = TRUE)
              AND (:visibleOnly IS NULL OR :visibleOnly = FALSE OR p.isVisible = TRUE)
            ORDER BY p.startDate DESC
            """)
    Page<AcademicPeriodEntity> findFiltered(@Param("institutionId") UUID institutionId,
                                            @Param("activeOnly") Boolean activeOnly,
                                            @Param("visibleOnly") Boolean visibleOnly,
                                            Pageable pageable);
}
