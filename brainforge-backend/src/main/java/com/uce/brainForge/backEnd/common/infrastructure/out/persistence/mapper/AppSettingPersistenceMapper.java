package com.uce.brainForge.backEnd.common.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.common.domain.model.AppSetting;
import com.uce.brainForge.backEnd.common.infrastructure.out.persistence.entity.AppSettingEntity;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

public final class AppSettingPersistenceMapper {

    private AppSettingPersistenceMapper() {
    }

    public static AppSetting toDomain(AppSettingEntity entity) {
        return AppSetting.builder()
                .key(entity.getKey())
                .value(entity.getValue())
                .valueType(entity.getValueType())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static AppSettingEntity toEntity(AppSetting domain) {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        AppSettingEntity entity = new AppSettingEntity();
        entity.setKey(domain.getKey());
        entity.setValue(domain.getValue() != null ? domain.getValue() : Map.of());
        entity.setValueType(domain.getValueType() != null ? domain.getValueType() : "json");
        entity.setCreatedAt(domain.getCreatedAt() != null ? domain.getCreatedAt() : now);
        entity.setUpdatedAt(domain.getUpdatedAt() != null ? domain.getUpdatedAt() : now);
        return entity;
    }
}
