package com.uce.brainForge.backEnd.common.domain.repository;

import com.uce.brainForge.backEnd.common.domain.model.AppSetting;

import java.util.Optional;

public interface AppSettingRepository {
    AppSetting save(AppSetting setting);

    Optional<AppSetting> findByKey(String key);

    boolean existsByKey(String key);

    void deleteByKey(String key);
}
