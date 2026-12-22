package com.uce.brainForge.backEnd.notifications.application.query.usecase;

import com.uce.brainForge.backEnd.notifications.application.query.port.in.CountUnreadNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class CountUnreadNotificationsUseCaseImpl implements CountUnreadNotificationsUseCase {

    private final NotificationReadPort notificationReadPort;

    public CountUnreadNotificationsUseCaseImpl(NotificationReadPort notificationReadPort) {
        this.notificationReadPort = notificationReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public long execute(UUID userId) {
        return notificationReadPort.countUnreadByUserId(userId);
    }
}
