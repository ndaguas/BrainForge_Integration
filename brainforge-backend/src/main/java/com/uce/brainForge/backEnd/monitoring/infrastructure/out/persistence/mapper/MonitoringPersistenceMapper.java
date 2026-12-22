package com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;
import com.uce.brainForge.backEnd.monitoring.domain.model.LogLevel;
import com.uce.brainForge.backEnd.monitoring.domain.model.SystemLog;
import com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.entity.SystemLogEntity;

public final class MonitoringPersistenceMapper {

    private MonitoringPersistenceMapper() {
    }

    public static SystemLogEntity toEntity(SystemLog domain) {
        SystemLogEntity entity = new SystemLogEntity();
        entity.setId(domain.getId());
        entity.setLevel(domain.getLevel().name());
        entity.setCategory(domain.getCategory());
        entity.setAction(domain.getAction());
        entity.setActorUserId(domain.getActorUserId());
        entity.setResourceType(domain.getResourceType());
        entity.setResourceId(domain.getResourceId());
        entity.setMessage(domain.getMessage());
        entity.setDetails(CollectionUtils.mutableMap(domain.getDetails()));
        entity.setIpAddress(domain.getIpAddress());
        entity.setCreatedAt(domain.getCreatedAt());
        return entity;
    }

    public static SystemLog toDomain(SystemLogEntity entity) {
        return SystemLog.builder()
                .id(entity.getId())
                .level(LogLevel.fromString(entity.getLevel()))
                .category(entity.getCategory())
                .action(entity.getAction())
                .actorUserId(entity.getActorUserId())
                .resourceType(entity.getResourceType())
                .resourceId(entity.getResourceId())
                .message(entity.getMessage())
                .details(CollectionUtils.unmodifiableMap(entity.getDetails()))
                .ipAddress(entity.getIpAddress())
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public static SystemLogView toView(SystemLogEntity entity) {
        return new SystemLogView(
                entity.getId(),
                entity.getLevel(),
                entity.getCategory(),
                entity.getAction(),
                entity.getActorUserId(),
                entity.getResourceType(),
                entity.getResourceId(),
                entity.getMessage(),
                CollectionUtils.unmodifiableMap(entity.getDetails()),
                entity.getIpAddress(),
                entity.getCreatedAt()
        );
    }
}
