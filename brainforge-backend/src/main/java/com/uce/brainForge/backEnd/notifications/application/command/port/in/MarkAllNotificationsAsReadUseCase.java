package com.uce.brainForge.backEnd.notifications.application.command.port.in;

import java.util.UUID;

public interface MarkAllNotificationsAsReadUseCase {
    int execute(UUID requesterUserId);
}
