package com.uce.brainForge.backEnd.notifications.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;

import java.util.UUID;

public interface ListUserNotificationsByTypeUseCase {
    PageResult<NotificationView> execute(UUID userId, String type, boolean unreadOnly, PageQuery pageQuery);
}
