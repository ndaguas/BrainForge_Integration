package com.uce.brainForge.backEnd.notifications.application.query.port.out;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;

import java.util.List;
import java.util.UUID;

public interface NotificationReadPort {
    PageResult<NotificationView> findByUserId(UUID userId, boolean unreadOnly, PageQuery pageQuery);

    PageResult<NotificationView> findByUserIdFiltered(UUID userId, String type, boolean unreadOnly, PageQuery pageQuery);

    List<NotificationView> findLatestByUserId(UUID userId, int limit);

    PageResult<NotificationView> findAllFiltered(UUID userId, String type, Boolean isRead, PageQuery pageQuery);

    long countUnreadByUserId(UUID userId);
}
