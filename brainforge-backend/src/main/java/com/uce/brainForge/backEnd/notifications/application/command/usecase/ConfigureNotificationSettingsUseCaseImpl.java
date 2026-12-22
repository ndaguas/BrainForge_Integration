package com.uce.brainForge.backEnd.notifications.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.ConfigureNotificationSettingsUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.out.NotificationSettingsCommandPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

public class ConfigureNotificationSettingsUseCaseImpl implements ConfigureNotificationSettingsUseCase {

    private final NotificationSettingsCommandPort settingsCommandPort;

    public ConfigureNotificationSettingsUseCaseImpl(NotificationSettingsCommandPort settingsCommandPort) {
        this.settingsCommandPort = settingsCommandPort;
    }

    @Override
    @Transactional
    public Map<String, Object> execute(Map<String, Object> config) {
        if (config == null || config.isEmpty()) {
            throw new BusinessRuleException("NOTIFICATION_CONFIG_REQUIRED", "Notification configuration must not be empty");
        }
        return settingsCommandPort.saveSettings(config);
    }
}
