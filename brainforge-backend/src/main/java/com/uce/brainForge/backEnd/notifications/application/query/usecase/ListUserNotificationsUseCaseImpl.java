package com.uce.brainForge.backEnd.notifications.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ListUserNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class ListUserNotificationsUseCaseImpl implements ListUserNotificationsUseCase {

    private final NotificationReadPort notificationReadPort;

    public ListUserNotificationsUseCaseImpl(NotificationReadPort notificationReadPort) {
        this.notificationReadPort = notificationReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<NotificationView> execute(UUID userId, boolean unreadOnly, PageQuery pageQuery) {
        return notificationReadPort.findByUserId(userId, unreadOnly, pageQuery);
    }
}
