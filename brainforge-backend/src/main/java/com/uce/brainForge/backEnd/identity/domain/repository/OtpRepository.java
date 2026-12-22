package com.uce.brainForge.backEnd.identity.domain.repository;

import com.uce.brainForge.backEnd.identity.domain.model.Otp;
import com.uce.brainForge.backEnd.identity.domain.model.OtpPurpose;

import java.util.Optional;
import java.util.UUID;

public interface OtpRepository {
    Otp save(Otp otp);

    Optional<Otp> findLatestActive(UUID userId, OtpPurpose purpose);

    void invalidateActiveByUserIdAndPurpose(UUID userId, OtpPurpose purpose);
}
