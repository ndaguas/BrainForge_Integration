package com.uce.brainForge.backEnd.aimodels.infrastructure.config;

import com.uce.brainForge.backEnd.aimodels.application.command.port.in.ChangeAiModelStatusUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.CreateAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.DeleteAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.UpdateAiModelMetricsUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.UpdateAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.usecase.ChangeAiModelStatusUseCaseImpl;
import com.uce.brainForge.backEnd.aimodels.application.command.usecase.CreateAiModelUseCaseImpl;
import com.uce.brainForge.backEnd.aimodels.application.command.usecase.DeleteAiModelUseCaseImpl;
import com.uce.brainForge.backEnd.aimodels.application.command.usecase.UpdateAiModelMetricsUseCaseImpl;
import com.uce.brainForge.backEnd.aimodels.application.command.usecase.UpdateAiModelUseCaseImpl;
import com.uce.brainForge.backEnd.aimodels.application.query.port.in.CheckAiModelExistsUseCase;
import com.uce.brainForge.backEnd.aimodels.application.query.port.in.GetAiModelByIdUseCase;
import com.uce.brainForge.backEnd.aimodels.application.query.port.in.ListAiModelsUseCase;
import com.uce.brainForge.backEnd.aimodels.application.query.port.out.AiModelReadPort;
import com.uce.brainForge.backEnd.aimodels.application.query.usecase.CheckAiModelExistsUseCaseImpl;
import com.uce.brainForge.backEnd.aimodels.application.query.usecase.GetAiModelByIdUseCaseImpl;
import com.uce.brainForge.backEnd.aimodels.application.query.usecase.ListAiModelsUseCaseImpl;
import com.uce.brainForge.backEnd.aimodels.domain.repository.AiModelRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AiModelsConfig {

    @Bean
    public CreateAiModelUseCase createAiModelUseCase(AiModelRepository aiModelRepository) {
        return new CreateAiModelUseCaseImpl(aiModelRepository);
    }

    @Bean
    public UpdateAiModelUseCase updateAiModelUseCase(AiModelRepository aiModelRepository) {
        return new UpdateAiModelUseCaseImpl(aiModelRepository);
    }

    @Bean
    public ChangeAiModelStatusUseCase changeAiModelStatusUseCase(AiModelRepository aiModelRepository) {
        return new ChangeAiModelStatusUseCaseImpl(aiModelRepository);
    }

    @Bean
    public UpdateAiModelMetricsUseCase updateAiModelMetricsUseCase(AiModelRepository aiModelRepository) {
        return new UpdateAiModelMetricsUseCaseImpl(aiModelRepository);
    }

    @Bean
    public DeleteAiModelUseCase deleteAiModelUseCase(AiModelRepository aiModelRepository) {
        return new DeleteAiModelUseCaseImpl(aiModelRepository);
    }

    @Bean
    public GetAiModelByIdUseCase getAiModelByIdUseCase(AiModelReadPort aiModelReadPort) {
        return new GetAiModelByIdUseCaseImpl(aiModelReadPort);
    }

    @Bean
    public CheckAiModelExistsUseCase checkAiModelExistsUseCase(AiModelReadPort aiModelReadPort) {
        return new CheckAiModelExistsUseCaseImpl(aiModelReadPort);
    }

    @Bean
    public ListAiModelsUseCase listAiModelsUseCase(AiModelReadPort aiModelReadPort) {
        return new ListAiModelsUseCaseImpl(aiModelReadPort);
    }
}
