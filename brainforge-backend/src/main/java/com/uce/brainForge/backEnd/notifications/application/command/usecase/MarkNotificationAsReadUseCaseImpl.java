package com.uce.brainForge.backEnd.notifications.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.MarkNotificationAsReadUseCase;
import com.uce.brainForge.backEnd.notifications.domain.model.Notification;
import com.uce.brainForge.backEnd.notifications.domain.repository.NotificationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class MarkNotificationAsReadUseCaseImpl implements MarkNotificationAsReadUseCase {

    private final NotificationRepository notificationRepository;

    public MarkNotificationAsReadUseCaseImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public Notification execute(UUID notificationId, UUID requesterUserId) {
        Notification existing = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("NOTIFICATION_NOT_FOUND", "Notification not found: " + notificationId));
        if (!existing.getUserId().equals(requesterUserId)) {
            throw new ForbiddenException("NOTIFICATION_FORBIDDEN", "You can only modify your own notifications");
        }
        return notificationRepository.save(existing.markAsRead());
    }
}
