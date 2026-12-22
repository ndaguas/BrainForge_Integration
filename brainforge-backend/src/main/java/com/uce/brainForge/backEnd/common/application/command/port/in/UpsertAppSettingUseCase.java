package com.uce.brainForge.backEnd.common.application.command.port.in;

import com.uce.brainForge.backEnd.common.application.command.dto.UpsertAppSettingCommand;
import com.uce.brainForge.backEnd.common.domain.model.AppSetting;

public interface UpsertAppSettingUseCase {
    AppSetting execute(UpsertAppSettingCommand command);
}
