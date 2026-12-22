package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.TokenServicePort;
import com.uce.brainForge.backEnd.common.domain.exception.UnauthorizedException;
import com.uce.brainForge.backEnd.common.shared.ParsedRefreshToken;
import com.uce.brainForge.backEnd.identity.application.command.port.in.LogoutUseCase;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import org.springframework.transaction.annotation.Transactional;

public class LogoutUseCaseImpl implements LogoutUseCase {

    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenServicePort tokenServicePort;

    public LogoutUseCaseImpl(RefreshTokenRepository refreshTokenRepository, TokenServicePort tokenServicePort) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenServicePort = tokenServicePort;
    }

    @Override
    @Transactional
    public void execute(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        try {
            ParsedRefreshToken parsed = tokenServicePort.parseRefreshToken(rawRefreshToken);
            refreshTokenRepository.findByJti(parsed.jti())
                    .ifPresent(token -> refreshTokenRepository.revokeAllByFamilyId(token.getFamilyId()));
        } catch (UnauthorizedException ex) {
            String tokenHash = tokenServicePort.hashToken(rawRefreshToken);
            refreshTokenRepository.findByTokenHash(tokenHash)
                    .ifPresent(token -> refreshTokenRepository.revokeAllByFamilyId(token.getFamilyId()));
        }
    }
}
