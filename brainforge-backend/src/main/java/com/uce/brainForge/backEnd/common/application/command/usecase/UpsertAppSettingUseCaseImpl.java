package com.uce.brainForge.backEnd.common.application.command.usecase;

import com.uce.brainForge.backEnd.common.application.command.dto.UpsertAppSettingCommand;
import com.uce.brainForge.backEnd.common.application.command.port.in.UpsertAppSettingUseCase;
import com.uce.brainForge.backEnd.common.domain.model.AppSetting;
import com.uce.brainForge.backEnd.common.domain.repository.AppSettingRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpsertAppSettingUseCaseImpl implements UpsertAppSettingUseCase {

    private final AppSettingRepository appSettingRepository;

    public UpsertAppSettingUseCaseImpl(AppSettingRepository appSettingRepository) {
        this.appSettingRepository = appSettingRepository;
    }

    @Override
    @Transactional
    public AppSetting execute(UpsertAppSettingCommand command) {
        AppSetting setting = appSettingRepository.findByKey(command.key())
                .map(existing -> existing.update(command.value(), command.valueType()))
                .orElseGet(() -> AppSetting.create(command.key(), command.value(), command.valueType()));
        return appSettingRepository.save(setting);
    }
}
