package com.uce.brainForge.backEnd.notifications.application.command.port.out;

import java.util.Map;

public interface NotificationSettingsCommandPort {
    Map<String, Object> saveSettings(Map<String, Object> config);
}
