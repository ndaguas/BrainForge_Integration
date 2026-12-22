package com.uce.brainForge.backEnd.monitoring.application.command.usecase;

import com.uce.brainForge.backEnd.monitoring.application.command.dto.RecordSystemLogCommand;
import com.uce.brainForge.backEnd.monitoring.application.command.port.in.RecordSystemLogUseCase;
import com.uce.brainForge.backEnd.monitoring.domain.model.LogLevel;
import com.uce.brainForge.backEnd.monitoring.domain.model.SystemLog;
import com.uce.brainForge.backEnd.monitoring.domain.repository.SystemLogRepository;
import org.springframework.transaction.annotation.Transactional;

public class RecordSystemLogUseCaseImpl implements RecordSystemLogUseCase {

    private final SystemLogRepository systemLogRepository;

    public RecordSystemLogUseCaseImpl(SystemLogRepository systemLogRepository) {
        this.systemLogRepository = systemLogRepository;
    }

    @Override
    @Transactional
    public SystemLog execute(RecordSystemLogCommand command) {
        SystemLog log = SystemLog.create(
                LogLevel.fromString(command.level()),
                command.category(),
                command.action(),
                command.actorUserId(),
                command.resourceType(),
                command.resourceId(),
                command.message(),
                command.details(),
                command.ipAddress()
        );
        return systemLogRepository.save(log);
    }
}
