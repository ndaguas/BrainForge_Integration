package com.uce.brainForge.backEnd.common.application.query.usecase;

import com.uce.brainForge.backEnd.common.application.query.dto.AppSettingView;
import com.uce.brainForge.backEnd.common.application.query.port.in.GetAppSettingByKeyUseCase;
import com.uce.brainForge.backEnd.common.application.query.port.out.AppSettingReadPort;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;

public class GetAppSettingByKeyUseCaseImpl implements GetAppSettingByKeyUseCase {

    private final AppSettingReadPort appSettingReadPort;

    public GetAppSettingByKeyUseCaseImpl(AppSettingReadPort appSettingReadPort) {
        this.appSettingReadPort = appSettingReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public AppSettingView execute(String key) {
        return appSettingReadPort.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("APP_SETTING_NOT_FOUND", "Setting not found: " + key));
    }
}
