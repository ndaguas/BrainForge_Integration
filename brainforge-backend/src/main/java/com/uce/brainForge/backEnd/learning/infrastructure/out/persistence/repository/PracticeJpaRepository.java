package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.PracticeEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PracticeJpaRepository extends JpaRepository<PracticeEntity, UUID> {
    Optional<PracticeEntity> findByModuleIdAndOrderIndex(UUID moduleId, int orderIndex);

    List<PracticeEntity> findByModuleIdOrderByOrderIndexAsc(UUID moduleId);
}
