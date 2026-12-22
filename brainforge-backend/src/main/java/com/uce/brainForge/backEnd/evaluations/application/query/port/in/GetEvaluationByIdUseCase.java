package com.uce.brainForge.backEnd.evaluations.application.query.port.in;

import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;

import java.util.UUID;

public interface GetEvaluationByIdUseCase {
    EvaluationView execute(UUID id);
}
