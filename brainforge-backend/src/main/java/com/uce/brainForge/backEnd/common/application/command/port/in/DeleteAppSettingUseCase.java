package com.uce.brainForge.backEnd.common.application.command.port.in;

import com.uce.brainForge.backEnd.common.application.command.dto.DeleteAppSettingCommand;

public interface DeleteAppSettingUseCase {
    void execute(DeleteAppSettingCommand command);
}
