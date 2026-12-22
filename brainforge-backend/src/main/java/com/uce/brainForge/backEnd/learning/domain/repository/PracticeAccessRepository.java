package com.uce.brainForge.backEnd.learning.domain.repository;

import com.uce.brainForge.backEnd.learning.domain.model.PracticeAccess;

import java.util.Optional;
import java.util.UUID;

public interface PracticeAccessRepository {
    PracticeAccess save(PracticeAccess access);

    Optional<PracticeAccess> findById(UUID id);

    Optional<PracticeAccess> findByPracticeIdAndStudentId(UUID practiceId, UUID studentId);
}
