package com.uce.brainForge.backEnd.common.infrastructure.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt")
public record JwtProperties(
        String secret,
        String refreshSecret,
        long accessExpiration,
        long refreshExpiration
) {
    public JwtProperties {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("jwt.secret must not be blank");
        }
        if (refreshSecret == null || refreshSecret.isBlank()) {
            throw new IllegalArgumentException("jwt.refresh-secret must not be blank");
        }
        if (secret.equals(refreshSecret)) {
            throw new IllegalArgumentException("jwt.secret and jwt.refresh-secret must be distinct");
        }
        if (accessExpiration <= 0) {
            accessExpiration = 900_000L;
        }
        if (refreshExpiration <= 0) {
            refreshExpiration = 604_800_000L;
        }
    }
}
