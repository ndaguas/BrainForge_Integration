package com.uce.brainForge.backEnd.common.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.domain.model.AppSetting;
import com.uce.brainForge.backEnd.common.domain.repository.AppSettingRepository;
import com.uce.brainForge.backEnd.common.infrastructure.out.persistence.mapper.AppSettingPersistenceMapper;
import com.uce.brainForge.backEnd.common.infrastructure.out.persistence.repository.AppSettingJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class AppSettingPersistenceAdapter implements AppSettingRepository {

    private final AppSettingJpaRepository jpaRepository;

    public AppSettingPersistenceAdapter(AppSettingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public AppSetting save(AppSetting setting) {
        var saved = jpaRepository.save(AppSettingPersistenceMapper.toEntity(setting));
        return AppSettingPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<AppSetting> findByKey(String key) {
        return jpaRepository.findById(key).map(AppSettingPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsByKey(String key) {
        return jpaRepository.existsById(key);
    }

    @Override
    public void deleteByKey(String key) {
        jpaRepository.deleteById(key);
    }
}
