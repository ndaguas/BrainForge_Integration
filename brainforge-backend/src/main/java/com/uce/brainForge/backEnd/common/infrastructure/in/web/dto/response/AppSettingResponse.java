package com.uce.brainForge.backEnd.common.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.common.application.query.dto.AppSettingView;
import com.uce.brainForge.backEnd.common.domain.model.AppSetting;

import java.time.OffsetDateTime;

public record AppSettingResponse(
        String key,
        Object value,
        String valueType,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static AppSettingResponse fromDomain(AppSetting setting) {
        return new AppSettingResponse(
                setting.getKey(),
                setting.getValue(),
                setting.getValueType(),
                setting.getCreatedAt(),
                setting.getUpdatedAt()
        );
    }

    public static AppSettingResponse fromView(AppSettingView view) {
        return new AppSettingResponse(
                view.key(),
                view.value(),
                view.valueType(),
                view.createdAt(),
                view.updatedAt()
        );
    }
}
