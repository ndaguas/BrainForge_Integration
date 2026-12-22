package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.AccessRequestEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccessRequestJpaRepository extends JpaRepository<AccessRequestEntity, UUID> {
    Optional<AccessRequestEntity> findByUserId(UUID userId);

    @Query("""
            SELECT r FROM AccessRequestEntity r
            WHERE (:status IS NULL OR r.status = :status)
              AND (:institutionId IS NULL OR r.institutionId = :institutionId)
            ORDER BY r.createdAt DESC
            """)
    Page<AccessRequestEntity> findFiltered(@Param("status") String status,
                                           @Param("institutionId") UUID institutionId,
                                           Pageable pageable);
}
