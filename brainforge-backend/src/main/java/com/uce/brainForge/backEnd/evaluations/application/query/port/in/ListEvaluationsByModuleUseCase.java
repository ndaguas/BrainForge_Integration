package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;

import java.util.List;
import java.util.UUID;

public interface ListEvaluationsByModuleUseCase {
    List<EvaluationView> execute(UUID moduleId);
}
