package com.uce.brainForge.backEnd.notifications.infrastructure.out.adapter;

import com.uce.brainForge.backEnd.common.application.command.dto.UpsertAppSettingCommand;
import com.uce.brainForge.backEnd.common.application.command.port.in.UpsertAppSettingUseCase;
import com.uce.brainForge.backEnd.common.application.query.port.in.GetAppSettingByKeyUseCase;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.notifications.application.command.port.out.NotificationSettingsCommandPort;
import com.uce.brainForge.backEnd.notifications.application.query.port.out.NotificationSettingsReadPort;
import org.springframework.stereotype.Component;

import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class NotificationSettingsAdapter implements NotificationSettingsCommandPort, NotificationSettingsReadPort {

    private static final String SETTING_KEY = "notifications.config";

    private final UpsertAppSettingUseCase upsertAppSettingUseCase;
    private final GetAppSettingByKeyUseCase getAppSettingByKeyUseCase;

    public NotificationSettingsAdapter(UpsertAppSettingUseCase upsertAppSettingUseCase,
                                       GetAppSettingByKeyUseCase getAppSettingByKeyUseCase) {
        this.upsertAppSettingUseCase = upsertAppSettingUseCase;
        this.getAppSettingByKeyUseCase = getAppSettingByKeyUseCase;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> saveSettings(Map<String, Object> config) {
        var saved = upsertAppSettingUseCase.execute(new UpsertAppSettingCommand(
                SETTING_KEY, CollectionUtils.mutableMap(config), "json"));
        return saved.getValue() instanceof Map<?, ?> map
                ? CollectionUtils.unmodifiableMap((Map<String, Object>) map)
                : Map.of();
    }

    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> loadSettings() {
        try {
            var setting = getAppSettingByKeyUseCase.execute(SETTING_KEY);
            if (setting.value() instanceof Map<?, ?> map) {
                return CollectionUtils.unmodifiableMap((Map<String, Object>) map);
            }
        } catch (ResourceNotFoundException ignored) {
            // Return default notification settings
        }
        Map<String, Object> defaults = new LinkedHashMap<>();
        defaults.put("emailEnabled", true);
        defaults.put("inAppEnabled", true);
        defaults.put("notifyOnActivitySubmission", true);
        defaults.put("notifyOnEvaluationSubmission", true);
        defaults.put("notifyOnCourseEnrollment", true);
        return CollectionUtils.unmodifiableMap(defaults);
    }
}
