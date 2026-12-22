package com.uce.brainForge.backEnd.identity.application.query.usecase;

import com.uce.brainForge.backEnd.identity.application.query.dto.UserPreferenceView;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserPreferenceReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Transactional(readOnly = true)
public class GetUserPreferencesUseCaseImpl implements GetUserPreferencesUseCase {

    private final UserPreferenceReadPort userPreferenceReadPort;

    public GetUserPreferencesUseCaseImpl(UserPreferenceReadPort userPreferenceReadPort) {
        this.userPreferenceReadPort = userPreferenceReadPort;
    }

    @Override
    public UserPreferenceView execute(UUID userId) {
        return userPreferenceReadPort.findByUserId(userId)
                .orElseGet(() -> new UserPreferenceView(userId, Map.of(), null, null));
    }
}
