package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.identity.domain.model.Otp;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;
import com.uce.brainForge.backEnd.identity.domain.repository.OtpRepository;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.mapper.IdentityPersistenceMapper;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository.OtpJpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

@Repository
public class OtpPersistenceAdapter implements OtpRepository {

    private final OtpJpaRepository jpaRepository;

    public OtpPersistenceAdapter(OtpJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Otp save(Otp otp) {
        return IdentityPersistenceMapper.toDomain(jpaRepository.save(IdentityPersistenceMapper.toEntity(otp)));
    }

    @Override
    public Optional<Otp> findLatestActive(UUID userId, OtpPurpose purpose) {
        return jpaRepository.findFirstByUserIdAndPurposeAndUsedFalseOrderByCreatedAtDesc(userId, purpose.toDbValue())
                .map(IdentityPersistenceMapper::toDomain);
    }

    @Override
    public void invalidateActiveByUserIdAndPurpose(UUID userId, OtpPurpose purpose) {
        jpaRepository.invalidateActive(userId, purpose.toDbValue(), OffsetDateTime.now(ZoneOffset.UTC));
    }
}
