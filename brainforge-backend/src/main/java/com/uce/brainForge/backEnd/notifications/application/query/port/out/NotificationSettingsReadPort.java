package com.uce.brainForge.backEnd.notifications.application.query.port.out;

import java.util.Map;

public interface NotificationSettingsReadPort {
    Map<String, Object> loadSettings();
}
