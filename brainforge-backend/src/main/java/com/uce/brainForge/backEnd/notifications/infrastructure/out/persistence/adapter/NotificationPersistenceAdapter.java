package com.uce.brainForge.backEnd.notifications.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationReadPort;
import com.uce.brainForge.backEnd.notifications.domain.model.Notification;
import com.uce.brainForge.backEnd.notifications.domain.repository.NotificationRepository;
import com.uce.brainForge.backEnd.notifications.infrastructure.out.persistence.entity.NotificationEntity;
import com.uce.brainForge.backEnd.notifications.infrastructure.out.persistence.mapper.NotificationPersistenceMapper;
import com.uce.brainForge.backEnd.notifications.infrastructure.out.persistence.repository.NotificationJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class NotificationPersistenceAdapter implements NotificationRepository, NotificationReadPort {

    private final NotificationJpaRepository jpaRepository;

    public NotificationPersistenceAdapter(NotificationJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Notification save(Notification notification) {
        return NotificationPersistenceMapper.toDomain(
                jpaRepository.save(NotificationPersistenceMapper.toEntity(notification)));
    }

    @Override
    public Optional<Notification> findById(UUID id) {
        return jpaRepository.findById(id).map(NotificationPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Notification> findByUserIdAndSourceKey(UUID userId, String sourceKey) {
        return jpaRepository.findByUserIdAndSourceKey(userId, sourceKey)
                .map(NotificationPersistenceMapper::toDomain);
    }

    @Override
    public int markAllAsReadByUserId(UUID userId) {
        return jpaRepository.markAllAsReadByUserId(userId, OffsetDateTime.now(ZoneOffset.UTC));
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public PageResult<NotificationView> findByUserId(UUID userId, boolean unreadOnly, PageQuery pageQuery) {
        PageRequest pageable = PageRequest.of(pageQuery.page(), pageQuery.size());
        Page<NotificationEntity> page = unreadOnly
                ? jpaRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId, pageable)
                : jpaRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public PageResult<NotificationView> findByUserIdFiltered(UUID userId, String type, boolean unreadOnly, PageQuery pageQuery) {
        Page<NotificationEntity> page = jpaRepository.findByUserIdFiltered(
                userId, type, unreadOnly, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public List<NotificationView> findLatestByUserId(UUID userId, int limit) {
        return jpaRepository.findLatestByUserId(userId, PageRequest.of(0, limit)).stream()
                .map(this::toView)
                .toList();
    }

    @Override
    public PageResult<NotificationView> findAllFiltered(UUID userId, String type, Boolean isRead, PageQuery pageQuery) {
        Page<NotificationEntity> page = jpaRepository.findAllFiltered(
                userId, type, isRead, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public long countUnreadByUserId(UUID userId) {
        return jpaRepository.countByUserIdAndIsReadFalse(userId);
    }

    private NotificationView toView(NotificationEntity e) {
        return new NotificationView(
                e.getId(), e.getUserId(), e.getTitle(), e.getMessage(), e.getType(),
                e.isRead(), e.getReadAt(), CollectionUtils.unmodifiableMap(e.getMetadata()),
                e.getSourceKey(), e.getCreatedAt()
        );
    }
}
