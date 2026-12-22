package com.uce.brainForge.backEnd.common.application.query.usecase;

import com.uce.brainForge.backEnd.common.application.query.dto.AppSettingView;
import com.uce.brainForge.backEnd.common.application.query.port.in.ListAppSettingsUseCase;
import com.uce.brainForge.backEnd.common.application.query.port.out.AppSettingReadPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class ListAppSettingsUseCaseImpl implements ListAppSettingsUseCase {

    private final AppSettingReadPort appSettingReadPort;

    public ListAppSettingsUseCaseImpl(AppSettingReadPort appSettingReadPort) {
        this.appSettingReadPort = appSettingReadPort;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AppSettingView> execute(String valueType) {
        return appSettingReadPort.findAll(valueType);
    }
}
