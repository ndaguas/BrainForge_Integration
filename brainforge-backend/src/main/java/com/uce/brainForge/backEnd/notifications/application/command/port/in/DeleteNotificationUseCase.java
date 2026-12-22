package com.uce.brainForge.backEnd.notifications.application.command.port.in;

import com.uce.brainForge.backEnd.common.shared.UserRole;

import java.util.UUID;

public interface DeleteNotificationUseCase {
    void execute(UUID notificationId, UUID requesterUserId, UserRole requesterRole);
}
