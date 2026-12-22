package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.OtpEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OtpJpaRepository extends JpaRepository<OtpEntity, UUID> {
    Optional<OtpEntity> findFirstByUserIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(UUID userId, String purpose);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE OtpEntity o
            SET o.used = TRUE, o.updatedAt = :now
            WHERE o.userId = :userId AND o.purpose = :purpose AND o.used = FALSE
            """)
    int invalidateActive(@Param("userId") UUID userId,
                         @Param("purpose") String purpose,
                         @Param("now") OffsetDateTime now);
}
