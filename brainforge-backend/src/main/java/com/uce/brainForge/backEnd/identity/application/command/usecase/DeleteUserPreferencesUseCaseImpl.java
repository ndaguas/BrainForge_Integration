package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.identity.application.command.port.in.DeleteUserPreferencesUseCase;
import com.uce.brainForge.backEnd.identity.domain.repository.UserPreferenceRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteUserPreferencesUseCaseImpl implements DeleteUserPreferencesUseCase {

    private final UserPreferenceRepository userPreferenceRepository;

    public DeleteUserPreferencesUseCaseImpl(UserPreferenceRepository userPreferenceRepository) {
        this.userPreferenceRepository = userPreferenceRepository;
    }

    @Override
    @Transactional
    public void execute(UUID userId) {
        userPreferenceRepository.deleteByUserId(userId);
    }
}
