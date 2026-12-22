package com.uce.brainForge.backEnd.notifications.application.query.port.in;

import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;

import java.util.List;
import java.util.UUID;

public interface GetLatestNotificationsUseCase {
    List<NotificationView> execute(UUID userId, int limit);
}
