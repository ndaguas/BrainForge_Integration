package com.uce.brainForge.backEnd.notifications.application.query.port.in;

import java.util.UUID;

public interface CountUnreadNotificationsUseCase {
    long execute(UUID userId);
}
