package com.uce.brainForge.backEnd.learning.domain.repository;

import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;

import java.util.Optional;
import java.util.UUID;

public interface ActivityAttemptRepository {
    ActivityAttempt save(ActivityAttempt attempt);

    Optional<ActivityAttempt> findById(UUID id);

    Optional<ActivityAttempt> findPendingByActivityIdAndStudentId(UUID activityId, UUID studentId);

    long countByActivityIdAndStudentId(UUID activityId, UUID studentId);

    int findMaxAttemptNumber(UUID activityId, UUID studentId);
}
