package com.uce.brainForge.backEnd.notifications.application.command.port.in;

import com.uce.brainForge.backEnd.notifications.application.command.dto.SendNotificationCommand;
import com.uce.brainForge.backEnd.notifications.domain.model.Notification;

public interface SendNotificationUseCase {
    Notification execute(SendNotificationCommand command);
}
