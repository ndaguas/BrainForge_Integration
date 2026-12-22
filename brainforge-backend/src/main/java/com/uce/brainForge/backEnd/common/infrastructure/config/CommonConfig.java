package com.uce.brainForge.backEnd.common.infrastructure.config;

import com.uce.brainForge.backEnd.common.application.command.port.in.DeleteAppSettingUseCase;
import com.uce.brainForge.backEnd.common.application.command.port.in.UpsertAppSettingUseCase;
import com.uce.brainForge.backEnd.common.application.command.usecase.DeleteAppSettingUseCaseImpl;
import com.uce.brainForge.backEnd.common.application.command.usecase.UpsertAppSettingUseCaseImpl;
import com.uce.brainForge.backEnd.common.application.query.port.in.GetAppSettingByKeyUseCase;
import com.uce.brainForge.backEnd.common.application.query.port.in.ListAppSettingsUseCase;
import com.uce.brainForge.backEnd.common.application.query.port.out.AppSettingReadPort;
import com.uce.brainForge.backEnd.common.application.query.usecase.GetAppSettingByKeyUseCaseImpl;
import com.uce.brainForge.backEnd.common.application.query.usecase.ListAppSettingsUseCaseImpl;
import com.uce.brainForge.backEnd.common.domain.repository.AppSettingRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CommonConfig {

    @Bean
    public UpsertAppSettingUseCase upsertAppSettingUseCase(AppSettingRepository appSettingRepository) {
        return new UpsertAppSettingUseCaseImpl(appSettingRepository);
    }

    @Bean
    public DeleteAppSettingUseCase deleteAppSettingUseCase(AppSettingRepository appSettingRepository) {
        return new DeleteAppSettingUseCaseImpl(appSettingRepository);
    }

    @Bean
    public GetAppSettingByKeyUseCase getAppSettingByKeyUseCase(AppSettingReadPort appSettingReadPort) {
        return new GetAppSettingByKeyUseCaseImpl(appSettingReadPort);
    }

    @Bean
    public ListAppSettingsUseCase listAppSettingsUseCase(AppSettingReadPort appSettingReadPort) {
        return new ListAppSettingsUseCaseImpl(appSettingReadPort);
    }
}
