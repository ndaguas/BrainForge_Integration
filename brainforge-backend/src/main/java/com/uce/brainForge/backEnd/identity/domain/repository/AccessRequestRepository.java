package com.uce.brainForge.backEnd.identity.domain.repository;

import com.uce.brainForge.backEnd.identity.domain.model.AccessRequest;

import java.util.Optional;
import java.util.UUID;

public interface AccessRequestRepository {
    AccessRequest save(AccessRequest accessRequest);

    Optional<AccessRequest> findById(UUID id);

    Optional<AccessRequest> findByUserId(UUID userId);
}
