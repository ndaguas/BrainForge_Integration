package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.DepartmentEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface DepartmentJpaRepository extends JpaRepository<DepartmentEntity, UUID> {
    Optional<DepartmentEntity> findByInstitutionIdAndNameIgnoreCase(UUID institutionId, String name);

    @Query("""
            SELECT d FROM DepartmentEntity d
            WHERE (:institutionId IS NULL OR d.institutionId = :institutionId)
              AND (:activeOnly IS NULL OR :activeOnly = FALSE OR d.isActive = TRUE)
            ORDER BY d.name ASC
            """)
    Page<DepartmentEntity> findFiltered(@Param("institutionId") UUID institutionId,
                                        @Param("activeOnly") Boolean activeOnly,
                                        Pageable pageable);
}
