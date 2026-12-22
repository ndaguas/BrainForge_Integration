package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.identity.application.query.dto.UserPreferenceView;
import com.uce.brainForge.backEnd.identity.application.query.port.out.UserPreferenceReadPort;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository.UserPreferenceJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class UserPreferenceQueryAdapter implements UserPreferenceReadPort {

    private final UserPreferenceJpaRepository readJpaRepository;

    public UserPreferenceQueryAdapter(UserPreferenceJpaRepository readJpaRepository) {
        this.readJpaRepository = readJpaRepository;
    }

    @Override
    public Optional<UserPreferenceView> findByUserId(UUID userId) {
        return readJpaRepository.findByUserId(userId)
                .map(e -> new UserPreferenceView(
                        e.getUserId(),
                        CollectionUtils.unmodifiableMap(e.getPreferences()),
                        e.getCreatedAt(),
                        e.getUpdatedAt()
                ));
    }
}
