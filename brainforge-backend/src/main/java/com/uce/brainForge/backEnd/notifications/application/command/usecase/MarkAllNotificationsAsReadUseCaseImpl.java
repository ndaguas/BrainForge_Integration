package com.uce.brainForge.backEnd.notifications.application.command.usecase;

import com.uce.brainForge.backEnd.notifications.application.command.port.in.MarkAllNotificationsAsReadUseCase;
import com.uce.brainForge.backEnd.notifications.domain.repository.NotificationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class MarkAllNotificationsAsReadUseCaseImpl implements MarkAllNotificationsAsReadUseCase {

    private final NotificationRepository notificationRepository;

    public MarkAllNotificationsAsReadUseCaseImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public int execute(UUID requesterUserId) {
        return notificationRepository.markAllAsReadByUserId(requesterUserId);
    }
}
