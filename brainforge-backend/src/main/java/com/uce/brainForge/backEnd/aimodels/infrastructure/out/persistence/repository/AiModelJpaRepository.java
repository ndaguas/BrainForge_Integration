package com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.entity.AiModelEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AiModelJpaRepository extends JpaRepository<AiModelEntity, UUID> {
    Optional<AiModelEntity> findByNameAndVersion(String name, String version);

    @Query("""
            SELECT m FROM AiModelEntity m
            WHERE (:modelType IS NULL OR m.modelType = :modelType)
              AND (:activeOnly IS NULL OR :activeOnly = FALSE OR m.isActive = TRUE)
            ORDER BY m.name ASC, m.version DESC
            """)
    Page<AiModelEntity> findFiltered(@Param("modelType") String modelType,
                                     @Param("activeOnly") Boolean activeOnly,
                                     Pageable pageable);
}
