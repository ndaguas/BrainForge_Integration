package com.uce.brainForge.backEnd.common.infrastructure.security;

import com.uce.brainForge.backEnd.common.application.port.out.TokenServicePort;
import com.uce.brainForge.backEnd.common.domain.exception.UnauthorizedException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.GeneratedRefreshToken;
import com.uce.brainForge.backEnd.common.shared.ParsedRefreshToken;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.HexFormat;
import java.util.UUID;

@Service
public class JwtTokenService implements TokenServicePort {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROLE = "role";
    private static final String CLAIM_TOKEN_TYPE = "type";
    private static final String CLAIM_FAMILY_ID = "familyId";
    private static final String TYPE_ACCESS = "ACCESS";
    private static final String TYPE_REFRESH = "REFRESH";

    private final Key accessKey;
    private final Key refreshKey;
    private final JwtParser accessParser;
    private final JwtParser refreshParser;
    private final long accessExpirationMs;
    private final long refreshExpirationMs;

    public JwtTokenService(JwtProperties properties) {
        this.accessKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.secret()));
        this.refreshKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(properties.refreshSecret()));
        this.accessParser = Jwts.parserBuilder().setSigningKey(accessKey).build();
        this.refreshParser = Jwts.parserBuilder().setSigningKey(refreshKey).build();
        this.accessExpirationMs = properties.accessExpiration();
        this.refreshExpirationMs = properties.refreshExpiration();
    }

    @Override
    public String generateAccessToken(AuthenticatedUser user) {
        if (user == null || user.userId() == null || user.email() == null || user.role() == null) {
            throw new IllegalArgumentException("AuthenticatedUser fields must not be null");
        }
        Instant now = Instant.now();
        return Jwts.builder()
                .setId(UUID.randomUUID().toString())
                .setSubject(user.email())
                .claim(CLAIM_USER_ID, user.userId().toString())
                .claim(CLAIM_ROLE, user.role().asAuthority())
                .claim(CLAIM_TOKEN_TYPE, TYPE_ACCESS)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(now.plusMillis(accessExpirationMs)))
                .signWith(accessKey, SignatureAlgorithm.HS256)
                .compact();
    }

    @Override
    public GeneratedRefreshToken generateRefreshToken(AuthenticatedUser user, UUID existingFamilyId) {
        if (user == null || user.userId() == null || user.email() == null) {
            throw new IllegalArgumentException("AuthenticatedUser fields must not be null");
        }
        UUID jti = UUID.randomUUID();
        UUID familyId = existingFamilyId != null ? existingFamilyId : UUID.randomUUID();
        Instant now = Instant.now();
        Instant expiresAtInstant = now.plusMillis(refreshExpirationMs);

        String rawToken = Jwts.builder()
                .setId(jti.toString())
                .setSubject(user.email())
                .claim(CLAIM_USER_ID, user.userId().toString())
                .claim(CLAIM_FAMILY_ID, familyId.toString())
                .claim(CLAIM_TOKEN_TYPE, TYPE_REFRESH)
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(expiresAtInstant))
                .signWith(refreshKey, SignatureAlgorithm.HS256)
                .compact();

        return new GeneratedRefreshToken(
                rawToken,
                hashToken(rawToken),
                jti,
                familyId,
                OffsetDateTime.ofInstant(expiresAtInstant, ZoneOffset.UTC)
        );
    }

    public AuthenticatedUser parseAccessToken(String token) {
        try {
            Claims claims = accessParser.parseClaimsJws(token).getBody();
            if (!TYPE_ACCESS.equals(claims.get(CLAIM_TOKEN_TYPE, String.class))) {
                throw new UnauthorizedException("INVALID_ACCESS_TOKEN", "Invalid token type");
            }
            UUID userId = UUID.fromString(claims.get(CLAIM_USER_ID, String.class));
            String email = claims.getSubject();
            UserRole role = UserRole.fromDbValue(claims.get(CLAIM_ROLE, String.class));
            return new AuthenticatedUser(userId, email, role);
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("INVALID_ACCESS_TOKEN", "Access token is invalid or expired");
        }
    }

    @Override
    public ParsedRefreshToken parseRefreshToken(String refreshToken) {
        try {
            Claims claims = refreshParser.parseClaimsJws(refreshToken).getBody();
            if (!TYPE_REFRESH.equals(claims.get(CLAIM_TOKEN_TYPE, String.class))) {
                throw new UnauthorizedException("INVALID_REFRESH_TOKEN", "Invalid token type");
            }
            UUID jti = UUID.fromString(claims.getId());
            UUID familyId = UUID.fromString(claims.get(CLAIM_FAMILY_ID, String.class));
            UUID userId = UUID.fromString(claims.get(CLAIM_USER_ID, String.class));
            String email = claims.getSubject();
            OffsetDateTime expiresAt = OffsetDateTime.ofInstant(claims.getExpiration().toInstant(), ZoneOffset.UTC);
            return new ParsedRefreshToken(jti, familyId, userId, email, expiresAt);
        } catch (UnauthorizedException ex) {
            throw ex;
        } catch (JwtException | IllegalArgumentException ex) {
            throw new UnauthorizedException("INVALID_REFRESH_TOKEN", "Refresh token is invalid or expired");
        }
    }

    @Override
    public String hashToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            throw new IllegalArgumentException("Token to hash must not be blank");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hashBytes);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm not available", ex);
        }
    }

    @Override
    public long getAccessExpirationSeconds() {
        return accessExpirationMs / 1000L;
    }
}
