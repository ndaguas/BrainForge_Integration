package com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.identity.domain.model.UserPreference;
import com.uce.brainForge.backEnd.identity.domain.repository.UserPreferenceRepository;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.mapper.IdentityPersistenceMapper;
import com.uce.brainForge.backEnd.identity.infrastructure.out.persistence.repository.UserPreferenceJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class UserPreferencePersistenceAdapter implements UserPreferenceRepository {

    private final UserPreferenceJpaRepository jpaRepository;

    public UserPreferencePersistenceAdapter(UserPreferenceJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public UserPreference save(UserPreference preference) {
        return IdentityPersistenceMapper.toDomain(jpaRepository.save(IdentityPersistenceMapper.toEntity(preference)));
    }

    @Override
    public Optional<UserPreference> findByUserId(UUID userId) {
        return jpaRepository.findById(userId).map(IdentityPersistenceMapper::toDomain);
    }

    @Override
    public void deleteByUserId(UUID userId) {
        if (jpaRepository.existsById(userId)) {
            jpaRepository.deleteById(userId);
        }
    }
}
