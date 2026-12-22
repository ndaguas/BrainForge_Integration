package com.uce.brainForge.backEnd.learning.domain.repository;

import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;

import java.util.Optional;
import java.util.UUID;

public interface UserProgressRepository {
    UserProgress save(UserProgress progress);

    Optional<UserProgress> findByStudentIdAndActivityId(UUID studentId, UUID activityId);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
