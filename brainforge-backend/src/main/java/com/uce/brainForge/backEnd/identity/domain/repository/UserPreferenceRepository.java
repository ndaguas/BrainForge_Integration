package com.uce.brainForge.backEnd.identity.domain.repository;

import com.uce.brainForge.backEnd.identity.domain.model.UserPreference;

import java.util.Optional;
import java.util.UUID;

public interface UserPreferenceRepository {
    UserPreference save(UserPreference preference);

    Optional<UserPreference> findByUserId(UUID userId);

    void deleteByUserId(UUID userId);
}
