package com.uce.brainForge.backEnd.identity.application.command.port.in;

import com.uce.brainForge.backEnd.identity.domain.model.UserPreference;

import java.util.Map;
import java.util.UUID;

public interface ReplaceUserPreferencesUseCase {
    UserPreference execute(UUID userId, Map<String, Object> preferences);
}
