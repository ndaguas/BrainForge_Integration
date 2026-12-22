package com.uce.brainForge.backEnd.identity.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.application.port.out.TokenServicePort;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.GeneratedRefreshToken;
import com.uce.brainForge.backEnd.identity.application.command.dto.AuthTokensResult;
import com.uce.brainForge.backEnd.identity.application.command.port.in.LoginUseCase;
import com.uce.brainForge.backEnd.identity.domain.exception.InvalidCredentialsException;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.RefreshToken;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;

public class LoginUseCaseImpl implements LoginUseCase {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordHasher passwordHasher;
    private final TokenServicePort tokenServicePort;

    public LoginUseCaseImpl(UserRepository userRepository,
                            RefreshTokenRepository refreshTokenRepository,
                            PasswordHasher passwordHasher,
                            TokenServicePort tokenServicePort) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordHasher = passwordHasher;
        this.tokenServicePort = tokenServicePort;
    }

    @Override
    @Transactional
    public AuthTokensResult execute(String rawEmail, String rawPassword) {
        Email email = Email.of(rawEmail);
        User user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        if (!user.isActive()) {
            throw new InvalidCredentialsException("ACCOUNT_DISABLED", "Account is deactivated");
        }
        if (!user.isEmailVerified()) {
            throw new InvalidCredentialsException("EMAIL_NOT_VERIFIED", "Email must be verified before logging in");
        }

        User loggedIn = userRepository.save(user.recordLogin());
        AuthenticatedUser principal = new AuthenticatedUser(loggedIn.getId(), loggedIn.getEmail().value(), loggedIn.getRole());
        String accessToken = tokenServicePort.generateAccessToken(principal);
        GeneratedRefreshToken refresh = tokenServicePort.generateRefreshToken(principal, null);
        refreshTokenRepository.save(RefreshToken.createNew(
                refresh.jti(), refresh.familyId(), loggedIn.getId(), refresh.tokenHash(), refresh.expiresAt()
        ));
        return new AuthTokensResult(
                accessToken,
                refresh.rawToken(),
                "Bearer",
                tokenServicePort.getAccessExpirationSeconds(),
                loggedIn.getId(),
                loggedIn.getEmail().value(),
                loggedIn.getFullName(),
                loggedIn.getRole(),
                loggedIn.isEmailVerified(),
                loggedIn.isPasswordChangeRequired()
        );
    }
}
