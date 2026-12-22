package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.identity.application.command.port.in.ReplaceUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.domain.model.UserPreference;
import com.uce.brainForge.backEnd.identity.domain.repository.UserPreferenceRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

public class ReplaceUserPreferencesUseCaseImpl implements ReplaceUserPreferencesUseCase {

    private final UserPreferenceRepository userPreferenceRepository;
    private final UserRepository userRepository;

    public ReplaceUserPreferencesUseCaseImpl(UserPreferenceRepository userPreferenceRepository,
                                             UserRepository userRepository) {
        this.userPreferenceRepository = userPreferenceRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserPreference execute(UUID userId, Map<String, Object> preferences) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("USER_NOT_FOUND", "User not found: " + userId);
        }
        UserPreference updated = userPreferenceRepository.findByUserId(userId)
                .map(existing -> existing.replace(preferences))
                .orElseGet(() -> UserPreference.create(userId, preferences));
        return userPreferenceRepository.save(updated);
    }
}
