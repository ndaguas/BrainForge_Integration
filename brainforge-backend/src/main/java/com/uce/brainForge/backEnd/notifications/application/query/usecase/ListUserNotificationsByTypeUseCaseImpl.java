package com.uce.brainForge.backEnd.notifications.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ListUserNotificationsByTypeUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class ListUserNotificationsByTypeUseCaseImpl implements ListUserNotificationsByTypeUseCase {

    private final NotificationReadPort notificationReadPort;

    public ListUserNotificationsByTypeUseCaseImpl(NotificationReadPort notificationReadPort) {
        this.notificationReadPort = notificationReadPort;
    }

    @Override
    public PageResult<NotificationView> execute(UUID userId, String type, boolean unreadOnly, PageQuery pageQuery) {
        String normalizedType = (type != null && !type.isBlank()) ? type.trim().toLowerCase(Locale.ROOT) : null;
        return notificationReadPort.findByUserIdFiltered(userId, normalizedType, unreadOnly, pageQuery);
    }
}
