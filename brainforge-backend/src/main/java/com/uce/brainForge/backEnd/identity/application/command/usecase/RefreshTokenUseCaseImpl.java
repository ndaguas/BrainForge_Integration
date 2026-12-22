package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.TokenServicePort;
import com.uce.brainForge.backEnd.common.domain.exception.UnauthorizedException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.GeneratedRefreshToken;
import com.uce.brainForge.backEnd.common.shared.ParsedRefreshToken;
import com.uce.brainForge.backEnd.identity.application.command.dto.AuthTokensResult;
import com.uce.brainForge.backEnd.identity.application.command.port.in.RefreshTokenUseCase;
import com.uce.brainForge.backEnd.identity.domain.exception.InvalidTokenException;
import com.uce.brainForge.backEnd.identity.domain.model.RefreshToken;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class RefreshTokenUseCaseImpl implements RefreshTokenUseCase {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenServicePort tokenServicePort;

    public RefreshTokenUseCaseImpl(UserRepository userRepository,
                                   RefreshTokenRepository refreshTokenRepository,
                                   TokenServicePort tokenServicePort) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenServicePort = tokenServicePort;
    }

    @Override
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public AuthTokensResult execute(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new InvalidTokenException("Refresh token must not be blank");
        }
        ParsedRefreshToken parsed;
        try {
            parsed = tokenServicePort.parseRefreshToken(rawRefreshToken);
        } catch (UnauthorizedException ex) {
            throw new InvalidTokenException("Refresh token is invalid or expired");
        }

        RefreshToken stored = refreshTokenRepository.findByJti(parsed.jti())
                .orElseThrow(() -> new InvalidTokenException("Refresh token not recognized"));

        String presentedHash = tokenServicePort.hashToken(rawRefreshToken);
        if (!stored.getTokenHash().equals(presentedHash)) {
            refreshTokenRepository.revokeAllByFamilyId(stored.getFamilyId());
            throw new InvalidTokenException("TOKEN_REUSE_DETECTED", "Refresh token mismatch detected; session family revoked");
        }

        if (stored.isRevoked()) {
            refreshTokenRepository.revokeAllByFamilyId(stored.getFamilyId());
            throw new InvalidTokenException("TOKEN_REUSE_DETECTED", "Refresh token reuse detected; session family revoked");
        }

        if (stored.isExpired()) {
            throw new InvalidTokenException("REFRESH_TOKEN_EXPIRED", "Refresh token has expired");
        }

        User user = userRepository.findById(stored.getUserId())
                .orElseThrow(() -> new InvalidTokenException("User associated with refresh token no longer exists"));

        if (!user.isActive()) {
            refreshTokenRepository.revokeAllByUserId(user.getId());
            throw new InvalidTokenException("ACCOUNT_DISABLED", "User account is deactivated");
        }

        AuthenticatedUser principal = new AuthenticatedUser(user.getId(), user.getEmail().value(), user.getRole());
        String newAccessToken = tokenServicePort.generateAccessToken(principal);
        GeneratedRefreshToken nextRefresh = tokenServicePort.generateRefreshToken(principal, stored.getFamilyId());

        refreshTokenRepository.save(stored.revoke(nextRefresh.jti()));
        refreshTokenRepository.save(RefreshToken.createNew(
                nextRefresh.jti(), nextRefresh.familyId(), user.getId(),
                nextRefresh.tokenHash(), nextRefresh.expiresAt()
        ));

        return new AuthTokensResult(
                newAccessToken,
                nextRefresh.rawToken(),
                "Bearer",
                tokenServicePort.getAccessExpirationSeconds(),
                user.getId(),
                user.getEmail().value(),
                user.getFullName(),
                user.getRole(),
                user.isEmailVerified(),
                user.isPasswordChangeRequired()
        );
    }
}
