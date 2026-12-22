package com.uce.brainForge.backEnd.notifications.application.command.port.in;

import java.util.Map;

public interface ConfigureNotificationSettingsUseCase {
    Map<String, Object> execute(Map<String, Object> config);
}
