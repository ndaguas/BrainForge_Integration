package com.uce.brainForge.backEnd.notifications.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.notifications.infrastructure.out.persistence.entity.NotificationEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface NotificationJpaRepository extends JpaRepository<NotificationEntity, UUID> {
    Optional<NotificationEntity> findByUserIdAndSourceKey(UUID userId, String sourceKey);

    Page<NotificationEntity> findByUserIdOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    Page<NotificationEntity> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(UUID userId, Pageable pageable);

    long countByUserIdAndIsReadFalse(UUID userId);

    @Query("""
            SELECT n FROM NotificationEntity n
            WHERE n.userId = :userId
              AND (:type IS NULL OR n.type = :type)
              AND (:unreadOnly = FALSE OR n.isRead = FALSE)
            ORDER BY n.createdAt DESC
            """)
    Page<NotificationEntity> findByUserIdFiltered(@Param("userId") UUID userId,
                                                  @Param("type") String type,
                                                  @Param("unreadOnly") boolean unreadOnly,
                                                  Pageable pageable);

    @Query("SELECT n FROM NotificationEntity n WHERE n.userId = :userId ORDER BY n.createdAt DESC")
    List<NotificationEntity> findLatestByUserId(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
            SELECT n FROM NotificationEntity n
            WHERE (:userId IS NULL OR n.userId = :userId)
              AND (:type IS NULL OR n.type = :type)
              AND (:isRead IS NULL OR n.isRead = :isRead)
            ORDER BY n.createdAt DESC
            """)
    Page<NotificationEntity> findAllFiltered(@Param("userId") UUID userId,
                                             @Param("type") String type,
                                             @Param("isRead") Boolean isRead,
                                             Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE NotificationEntity n
            SET n.isRead = TRUE, n.readAt = :readAt
            WHERE n.userId = :userId AND n.isRead = FALSE
            """)
    int markAllAsReadByUserId(@Param("userId") UUID userId, @Param("readAt") OffsetDateTime readAt);
}
