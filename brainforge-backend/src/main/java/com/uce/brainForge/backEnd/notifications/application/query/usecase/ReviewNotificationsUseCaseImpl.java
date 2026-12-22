package com.uce.brainForge.backEnd.notifications.application.query.usecase;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.notifications.application.query.dto.NotificationView;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ReviewNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class ReviewNotificationsUseCaseImpl implements ReviewNotificationsUseCase {

    private final NotificationReadPort notificationReadPort;

    public ReviewNotificationsUseCaseImpl(NotificationReadPort notificationReadPort) {
        this.notificationReadPort = notificationReadPort;
    }

    @Override
    public PageResult<NotificationView> execute(UUID userId, String type, Boolean isRead, PageQuery pageQuery) {
        String normalizedType = (type != null && !type.isBlank()) ? type.trim().toLowerCase(Locale.ROOT) : null;
        return notificationReadPort.findAllFiltered(userId, normalizedType, isRead, pageQuery);
    }
}
