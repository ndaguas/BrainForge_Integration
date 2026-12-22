package com.uce.brainForge.backEnd.monitoring.application.command.port.in;

import com.uce.brainForge.backEnd.monitoring.application.command.dto.RecordSystemLogCommand;
import com.uce.brainForge.backEnd.monitoring.domain.model.SystemLog;

public interface RecordSystemLogUseCase {
    SystemLog execute(RecordSystemLogCommand command);
}
