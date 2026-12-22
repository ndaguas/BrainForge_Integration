package com.uce.brainForge.backEnd.notifications.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.DeleteNotificationUseCase;
import com.uce.brainForge.backEnd.notifications.domain.model.Notification;
import com.uce.brainForge.backEnd.notifications.domain.repository.NotificationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteNotificationUseCaseImpl implements DeleteNotificationUseCase {

    private final NotificationRepository notificationRepository;

    public DeleteNotificationUseCaseImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public void execute(UUID notificationId, UUID requesterUserId, UserRole requesterRole) {
        Notification existing = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("NOTIFICATION_NOT_FOUND", "Notification not found: " + notificationId));
        if (requesterRole != UserRole.ADMIN && !existing.getUserId().equals(requesterUserId)) {
            throw new ForbiddenException("NOTIFICATION_FORBIDDEN", "You can only delete your own notifications");
        }
        notificationRepository.deleteById(notificationId);
    }
}
