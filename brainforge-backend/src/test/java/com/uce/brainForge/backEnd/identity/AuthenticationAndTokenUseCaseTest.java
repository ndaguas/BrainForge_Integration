package com.uce.brainForge.backEnd.identity;

import com.uce.brainForge.backEnd.common.application.port.out.EmailSender;
import com.uce.brainForge.backEnd.common.application.port.out.PasswordHasher;
import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.infrastructure.security.JwtProperties;
import com.uce.brainForge.backEnd.common.infrastructure.security.JwtTokenService;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.identity.application.command.dto.AuthTokensResult;
import com.uce.brainForge.backEnd.identity.application.command.dto.RegisterUserCommand;
import com.uce.brainForge.backEnd.identity.application.command.port.out.OrganizationReferencePort;
import com.uce.brainForge.backEnd.identity.application.command.usecase.LoginUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.LogoutUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.RefreshTokenUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.RegisterUserUseCaseImpl;
import com.uce.brainForge.backEnd.identity.application.command.usecase.VerifyEmailOtpUseCaseImpl;
import com.uce.brainForge.backEnd.identity.domain.exception.InvalidCredentialsException;
import com.uce.brainForge.backEnd.identity.domain.exception.InvalidTokenException;
import com.uce.brainForge.backEnd.identity.domain.model.Email;
import com.uce.brainForge.backEnd.identity.domain.model.Otp;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.model.RefreshToken;
import com.uce.brainForge.backEnd.identity.domain.model.User;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthenticationAndTokenUseCaseTest {

    private InMemoryUserRepository userRepository;
    private InMemoryOtpRepository otpRepository;
    private InMemoryRefreshTokenRepository refreshTokenRepository;
    private JwtTokenService jwtTokenService;
    private String lastSentOtp;
    private RegisterUserUseCaseImpl registerUserUseCase;
    private LoginUseCaseImpl loginUseCase;
    private VerifyEmailOtpUseCaseImpl verifyEmailOtpUseCase;
    private RefreshTokenUseCaseImpl refreshTokenUseCase;
    private LogoutUseCaseImpl logoutUseCase;

    @BeforeEach
    void setUp() {
        userRepository = new InMemoryUserRepository();
        otpRepository = new InMemoryOtpRepository();
        refreshTokenRepository = new InMemoryRefreshTokenRepository();

        String accessSecret = Base64.getEncoder().encodeToString("brainforge-test-access-secret-key-256-bits!".getBytes());
        String refreshSecret = Base64.getEncoder().encodeToString("brainforge-test-refresh-secret-key-256-bit!".getBytes());
        jwtTokenService = new JwtTokenService(new JwtProperties(accessSecret, refreshSecret, 900_000L, 604_800_000L));

        PasswordHasher simpleHasher = new PasswordHasher() {
            @Override
            public String encode(String rawPassword) {
                return "HASH:" + rawPassword;
            }

            @Override
            public boolean matches(String rawPassword, String encodedPassword) {
                return ("HASH:" + rawPassword).equals(encodedPassword);
            }
        };

        EmailSender stubEmailSender = new EmailSender() {
            @Override
            public void sendNotification(String to, String recipientName, String subject, String body) {
            }

            @Override
            public void sendOtpVerification(String to, String recipientName, String otpCode, int expirationMinutes) {
                lastSentOtp = otpCode;
            }
        };

        OrganizationReferencePort stubOrgPort = new OrganizationReferencePort() {
            @Override
            public boolean institutionExists(UUID institutionId) {
                return true;
            }

            @Override
            public boolean departmentExists(UUID departmentId) {
                return true;
            }
        };

        registerUserUseCase = new RegisterUserUseCaseImpl(
                userRepository, otpRepository, simpleHasher, stubEmailSender, stubOrgPort);
        loginUseCase = new LoginUseCaseImpl(
                userRepository, refreshTokenRepository, simpleHasher, jwtTokenService);
        verifyEmailOtpUseCase = new VerifyEmailOtpUseCaseImpl(
                userRepository, otpRepository, simpleHasher);
        refreshTokenUseCase = new RefreshTokenUseCaseImpl(
                userRepository, refreshTokenRepository, jwtTokenService);
        logoutUseCase = new LogoutUseCaseImpl(
                refreshTokenRepository, jwtTokenService);
    }

    @Test
    void registerVerifyLoginRefreshRotationAndReuseDetection() {
        User registered = registerUserUseCase.execute(new RegisterUserCommand(
                "  Student.One@UCE.edu.ec ", "Password123!", "Student One",
                UserRole.STUDENT, null, null, null, null, "otro", false, false
        ));
        assertEquals("student.one@uce.edu.ec", registered.getEmail().value());
        assertNotNull(lastSentOtp);

        // Unverified account must be rejected on login
        assertThrows(InvalidCredentialsException.class,
                () -> loginUseCase.execute("STUDENT.ONE@uce.edu.ec", "Password123!"));

        // Verify OTP
        verifyEmailOtpUseCase.execute("student.one@uce.edu.ec", lastSentOtp);

        // Login succeeds and issues token pair
        AuthTokensResult loginResult = loginUseCase.execute("STUDENT.ONE@uce.edu.ec", "Password123!");
        assertNotNull(loginResult.accessToken());
        assertNotNull(loginResult.refreshToken());

        // Refresh rotates token
        AuthTokensResult rotated = refreshTokenUseCase.execute(loginResult.refreshToken());
        assertNotEquals(loginResult.refreshToken(), rotated.refreshToken());

        // Reusing old refresh token triggers family revocation
        assertThrows(InvalidTokenException.class, () -> refreshTokenUseCase.execute(loginResult.refreshToken()));

        // Even the newer token from the compromised family is now revoked
        assertThrows(InvalidTokenException.class, () -> refreshTokenUseCase.execute(rotated.refreshToken()));
    }

    @Test
    void otpVerificationLocksOutAfterMaxFailedAttempts() {
        registerUserUseCase.execute(new RegisterUserCommand(
                "brute@uce.edu.ec", "Password123!", "Brute Test",
                UserRole.STUDENT, null, null, null, null, null, false, false
        ));
        for (int i = 0; i < Otp.MAX_ATTEMPTS; i++) {
            assertThrows(BusinessRuleException.class,
                    () -> verifyEmailOtpUseCase.execute("brute@uce.edu.ec", "000000"));
        }
        // Even correct OTP now fails because max attempts marked OTP used
        assertThrows(BusinessRuleException.class,
                () -> verifyEmailOtpUseCase.execute("brute@uce.edu.ec", lastSentOtp));
    }

    @Test
    void logoutRevokesSessionFamily() {
        registerUserUseCase.execute(new RegisterUserCommand(
                "logout@uce.edu.ec", "Password123!", "Logout User",
                UserRole.STUDENT, null, null, null, null, null, true, false
        ));
        AuthTokensResult tokens = loginUseCase.execute("logout@uce.edu.ec", "Password123!");
        logoutUseCase.execute(tokens.refreshToken());
        assertThrows(InvalidTokenException.class, () -> refreshTokenUseCase.execute(tokens.refreshToken()));
        assertTrue(refreshTokenRepository.allRevoked());
    }

    private static final class InMemoryUserRepository implements UserRepository {
        private final Map<UUID, User> store = new HashMap<>();

        @Override
        public User save(User user) {
            UUID id = user.getId() != null ? user.getId() : UUID.randomUUID();
            User persisted = user.toBuilder().id(id).build();
            store.put(id, persisted);
            return persisted;
        }

        @Override
        public Optional<User> findById(UUID id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public Optional<User> findByEmail(Email email) {
            return store.values().stream().filter(u -> u.getEmail().value().equals(email.value())).findFirst();
        }

        @Override
        public boolean existsByEmail(Email email) {
            return findByEmail(email).isPresent();
        }

        @Override
        public boolean existsById(UUID id) {
            return store.containsKey(id);
        }

        @Override
        public long countActiveByRole(UserRole role) {
            return store.values().stream().filter(u -> u.isActive() && u.getRole() == role).count();
        }

        @Override
        public void deleteById(UUID id) {
            store.remove(id);
        }
    }

    private static final class InMemoryOtpRepository implements OtpRepository {
        private final Map<UUID, Otp> store = new HashMap<>();

        @Override
        public Otp save(Otp otp) {
            UUID id = otp.getId() != null ? otp.getId() : UUID.randomUUID();
            Otp persisted = otp.toBuilder().id(id).build();
            store.put(id, persisted);
            return persisted;
        }

        @Override
        public Optional<Otp> findLatestActive(UUID userId, OtpPurpose purpose) {
            return store.values().stream()
                    .filter(o -> o.getUserId().equals(userId) && o.getPurpose() == purpose && !o.isUsed())
                    .max((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()));
        }

        @Override
        public void invalidateActiveByUserIdAndPurpose(UUID userId, OtpPurpose purpose) {
            store.replaceAll((id, otp) ->
                    otp.getUserId().equals(userId) && otp.getPurpose() == purpose && !otp.isUsed()
                            ? otp.markAsUsed()
                            : otp);
        }
    }

    private static final class InMemoryRefreshTokenRepository implements RefreshTokenRepository {
        private final Map<UUID, RefreshToken> byJti = new HashMap<>();

        @Override
        public RefreshToken save(RefreshToken refreshToken) {
            UUID id = refreshToken.getId() != null ? refreshToken.getId() : UUID.randomUUID();
            RefreshToken persisted = refreshToken.toBuilder().id(id).build();
            byJti.put(persisted.getJti(), persisted);
            return persisted;
        }

        @Override
        public Optional<RefreshToken> findByJti(UUID jti) {
            return Optional.ofNullable(byJti.get(jti));
        }

        @Override
        public Optional<RefreshToken> findByTokenHash(String tokenHash) {
            return byJti.values().stream().filter(t -> t.getTokenHash().equals(tokenHash)).findFirst();
        }

        @Override
        public void revokeAllByFamilyId(UUID familyId) {
            byJti.replaceAll((k, t) -> t.getFamilyId().equals(familyId) ? t.revoke(null) : t);
        }

        @Override
        public void revokeAllByUserId(UUID userId) {
            byJti.replaceAll((k, t) -> t.getUserId().equals(userId) ? t.revoke(null) : t);
        }

        @Override
        public void deleteExpiredBefore(OffsetDateTime cutoff) {
            byJti.entrySet().removeIf(e -> e.getValue().getExpiresAt().isBefore(cutoff));
        }

        boolean allRevoked() {
            return byJti.values().stream().allMatch(RefreshToken::isRevoked);
        }
    }
}
