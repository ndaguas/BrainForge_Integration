package com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.application.port.out.SystemLogWriterPort;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.out.SystemLogReadPort;
import com.uce.brainForge.backEnd.monitoring.domain.model.LogLevel;
import com.uce.brainForge.backEnd.monitoring.domain.model.SystemLog;
import com.uce.brainForge.backEnd.monitoring.domain.repository.SystemLogRepository;
import com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.entity.SystemLogEntity;
import com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.mapper.MonitoringPersistenceMapper;
import com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.repository.SystemLogJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SystemLogPersistenceAdapter implements SystemLogRepository, SystemLogReadPort, SystemLogWriterPort {

    private final SystemLogJpaRepository jpaRepository;

    public SystemLogPersistenceAdapter(SystemLogJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public SystemLog save(SystemLog log) {
        return MonitoringPersistenceMapper.toDomain(jpaRepository.save(MonitoringPersistenceMapper.toEntity(log)));
    }

    @Override
    public void record(String level,
                       String category,
                       String action,
                       UUID actorUserId,
                       String resourceType,
                       String resourceId,
                       String message,
                       Map<String, Object> details,
                       String ipAddress) {
        SystemLog log = SystemLog.create(
                LogLevel.fromString(level), category, action, actorUserId,
                resourceType, resourceId, message, details, ipAddress
        );
        jpaRepository.save(MonitoringPersistenceMapper.toEntity(log));
    }

    @Override
    public PageResult<SystemLogView> findFiltered(String level,
                                                  String category,
                                                  UUID actorUserId,
                                                  String query,
                                                  OffsetDateTime from,
                                                  OffsetDateTime to,
                                                  PageQuery pageQuery) {
        String pattern = (query != null && !query.isBlank())
                ? "%" + query.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
        Page<SystemLogEntity> page = jpaRepository.findFiltered(
                level, category, actorUserId, pattern, from, to,
                PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(MonitoringPersistenceMapper::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public List<SystemLogView> findLatest(int limit) {
        return jpaRepository.findLatest(PageRequest.of(0, limit)).stream()
                .map(MonitoringPersistenceMapper::toView)
                .toList();
    }

    @Override
    public Optional<SystemLogView> findById(UUID id) {
        return jpaRepository.findById(id).map(MonitoringPersistenceMapper::toView);
    }
}
