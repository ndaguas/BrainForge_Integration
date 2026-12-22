package com.uce.brainForge.backEnd.notifications.application.query.usecase;

import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.GetLatestNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class GetLatestNotificationsUseCaseImpl implements GetLatestNotificationsUseCase {

    private final NotificationReadPort notificationReadPort;

    public GetLatestNotificationsUseCaseImpl(NotificationReadPort notificationReadPort) {
        this.notificationReadPort = notificationReadPort;
    }

    @Override
    public List<NotificationView> execute(UUID userId, int limit) {
        int safeLimit = Math.max(1, Math.min(limit, 50));
        return notificationReadPort.findLatestByUserId(userId, safeLimit);
    }
}
