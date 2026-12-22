package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.identity.domain.model.RefreshToken;
import com.uce.brainForge.backEnd.identity.domain.repository.RefreshTokenRepository;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.mapper.IdentityPersistenceMapper;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository.RefreshTokenJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RefreshTokenPersistenceAdapter implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository jpaRepository;

    public RefreshTokenPersistenceAdapter(RefreshTokenJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RefreshToken save(RefreshToken refreshToken) {
        return IdentityPersistenceMapper.toDomain(jpaRepository.save(IdentityPersistenceMapper.toEntity(refreshToken)));
    }

    @Override
    public Optional<RefreshToken> findByJti(UUID jti) {
        return jpaRepository.findByJti(jti).map(IdentityPersistenceMapper::toDomain);
    }

    @Override
    public Optional<RefreshToken> findByTokenHash(String tokenHash) {
        return jpaRepository.findByTokenHash(tokenHash).map(IdentityPersistenceMapper::toDomain);
    }

    @Override
    public void revokeAllByFamilyId(UUID familyId) {
        jpaRepository.revokeAllByFamilyId(familyId, OffsetDateTime.now(ZoneOffset.UTC));
    }

    @Override
    public void revokeAllByUserId(UUID userId) {
        jpaRepository.revokeAllByUserId(userId, OffsetDateTime.now(ZoneOffset.UTC));
    }

    @Override
    public void deleteExpiredBefore(OffsetDateTime cutoff) {
        jpaRepository.deleteExpiredBefore(cutoff);
    }
}
