package com.uce.brainForge.backEnd.learning.domain.repository;

import com.uce.brainForge.backEnd.learning.domain.model.Activity;

import java.util.Optional;
import java.util.UUID;

public interface ActivityRepository {
    Activity save(Activity activity);

    Optional<Activity> findById(UUID id);

    Optional<Activity> findByModuleIdAndOrderIndex(UUID moduleId, int orderIndex);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
