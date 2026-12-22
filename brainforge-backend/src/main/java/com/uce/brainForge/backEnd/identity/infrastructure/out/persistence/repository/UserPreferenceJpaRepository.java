package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.entity.UserPreferenceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserPreferenceJpaRepository extends JpaRepository<UserPreferenceEntity, UUID> {
    Optional<UserPreferenceEntity> findByUserId(UUID userId);
}
