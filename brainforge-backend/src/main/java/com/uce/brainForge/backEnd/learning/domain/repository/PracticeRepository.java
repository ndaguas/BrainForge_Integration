package com.uce.brainForge.backEnd.learning.domain.repository;

import com.uce.brainForge.backEnd.learning.domain.model.Practice;

import java.util.Optional;
import java.util.UUID;

public interface PracticeRepository {
    Practice save(Practice practice);

    Optional<Practice> findById(UUID id);

    Optional<Practice> findByModuleIdAndOrderIndex(UUID moduleId, int orderIndex);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
