package com.uce.brainForge.backEnd.common.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.command.dto.DeleteAppSettingCommand;
import com.uce.brainForge.backEnd.common.application.command.port.in.DeleteAppSettingUseCase;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.domain.repository.AppSettingRepository;
import org.springframework.transaction.annotation.Transactional;

public class DeleteAppSettingUseCaseImpl implements DeleteAppSettingUseCase {

    private final AppSettingRepository appSettingRepository;

    public DeleteAppSettingUseCaseImpl(AppSettingRepository appSettingRepository) {
        this.appSettingRepository = appSettingRepository;
    }

    @Override
    @Transactional
    public void execute(DeleteAppSettingCommand command) {
        if (!appSettingRepository.existsByKey(command.key())) {
            throw new ResourceNotFoundException("APP_SETTING_NOT_FOUND", "Setting not found: " + command.key());
        }
        appSettingRepository.deleteByKey(command.key());
    }
}
