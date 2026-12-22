package com.uce.brainForge.backEnd.notifications.application.command.port.in;

import com.uce.brainForge.backEnd.notifications.domain.model.Notification;

import java.util.UUID;

public interface MarkNotificationAsReadUseCase {
    Notification execute(UUID notificationId, UUID requesterUserId);
}
