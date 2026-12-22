package com.uce.brainForge.backEnd.common.application.query.port.in;

import com.uce.brainForge.backEnd.common.application.query.dto.AppSettingView;

public interface GetAppSettingByKeyUseCase {
    AppSettingView execute(String key);
}
