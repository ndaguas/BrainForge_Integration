package com.uce.brainForge.backEnd.notifications.application.query.usecase;

import com.uce.brainForge.backEnd.notifications.application.query.port.in.GetNotificationSettingsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationSettingsReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Transactional(readOnly = true)
public class GetNotificationSettingsUseCaseImpl implements GetNotificationSettingsUseCase {

    private final NotificationSettingsReadPort settingsReadPort;

    public GetNotificationSettingsUseCaseImpl(NotificationSettingsReadPort settingsReadPort) {
        this.settingsReadPort = settingsReadPort;
    }

    @Override
    public Map<String, Object> execute() {
        return settingsReadPort.loadSettings();
    }
}
