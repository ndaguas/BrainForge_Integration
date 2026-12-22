package com.uce.brainForge.backEnd.common.application.query.port.in;

import com.uce.brainForge.backEnd.common.application.query.dto.AppSettingView;

import java.util.List;

public interface ListAppSettingsUseCase {
    List<AppSettingView> execute(String valueType);
}
