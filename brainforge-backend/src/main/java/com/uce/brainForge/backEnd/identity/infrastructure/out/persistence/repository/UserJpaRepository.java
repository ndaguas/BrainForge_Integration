package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserJpaRepository extends JpaRepository<UserEntity, UUID> {
    Optional<UserEntity> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    long countByRoleAndIsActiveTrue(String role);

    List<UserEntity> findAllByIdIn(Collection<UUID> ids);

    @Query("""
            SELECT u FROM UserEntity u
            WHERE (:role IS NULL OR u.role = :role)
              AND (:active IS NULL OR u.isActive = :active)
              AND (:pattern IS NULL OR LOWER(u.fullName) LIKE :pattern OR LOWER(u.email) LIKE :pattern)
            ORDER BY u.createdAt DESC
            """)
    Page<UserEntity> search(@Param("pattern") String pattern,
                            @Param("role") String role,
                            @Param("active") Boolean active,
                            Pageable pageable);
}
