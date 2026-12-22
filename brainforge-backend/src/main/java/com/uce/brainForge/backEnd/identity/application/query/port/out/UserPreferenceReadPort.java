package com.uce.brainForge.backEnd.identity.application.query.port.out;

import com.uce.brainForge.backEnd.identity.application.query.dto.UserPreferenceView;

import java.util.Optional;
import java.util.UUID;

public interface UserPreferenceReadPort {
    Optional<UserPreferenceView> findByUserId(UUID userId);
}
