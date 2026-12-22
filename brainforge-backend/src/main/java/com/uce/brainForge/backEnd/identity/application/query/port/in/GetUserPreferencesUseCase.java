package com.uce.brainForge.backEnd.identity.application.query.port.in;

import com.uce.brainForge.backEnd.identity.application.query.dto.UserPreferenceView;

import java.util.UUID;

public interface GetUserPreferencesUseCase {
    UserPreferenceView execute(UUID userId);
}
