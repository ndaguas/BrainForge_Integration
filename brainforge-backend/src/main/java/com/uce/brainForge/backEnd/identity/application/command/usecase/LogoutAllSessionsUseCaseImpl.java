package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.identity.application.command.port.in.LogoutAllSessionsUseCase;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class LogoutAllSessionsUseCaseImpl implements LogoutAllSessionsUseCase {

    private final RefreshTokenRepository refreshTokenRepository;

    public LogoutAllSessionsUseCaseImpl(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Override
    @Transactional
    public void execute(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }
}
