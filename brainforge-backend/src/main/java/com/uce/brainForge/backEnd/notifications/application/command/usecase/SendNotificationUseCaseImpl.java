package com.uce.brainForge.backEnd.notifications.application.command.usecase;

import com.uce.brainForge.backEnd.notifications.application.command.dto.SendNotificationCommand;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.SendNotificationUseCase;
import com.uce.brainForge.backEnd.notifications.domain.model.Notification;
import com.uce.brainForge.backEnd.notifications.domain.model.NotificationType;
import com.uce.brainForge.backEnd.notifications.domain.repository.NotificationRepository;
import org.springframework.transaction.annotation.Transactional;

public class SendNotificationUseCaseImpl implements SendNotificationUseCase {

    private final NotificationRepository notificationRepository;

    public SendNotificationUseCaseImpl(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public Notification execute(SendNotificationCommand command) {
        NotificationType type = NotificationType.fromDbValue(command.type());
        Notification candidate = Notification.createNew(
                command.userId(), command.title(), command.message(), type, command.metadata(), command.sourceKey());
        if (candidate.getSourceKey() != null) {
            var existing = notificationRepository.findByUserIdAndSourceKey(candidate.getUserId(), candidate.getSourceKey());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        return notificationRepository.save(candidate);
    }
}
