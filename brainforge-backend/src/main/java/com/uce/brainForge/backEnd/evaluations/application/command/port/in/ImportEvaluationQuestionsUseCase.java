package com.uce.brainForge.backEnd.evaluations.application.command.port.in;

import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;

import java.io.InputStream;
import java.util.UUID;

public interface ImportEvaluationQuestionsUseCase {
    Evaluation execute(UUID evaluationId, InputStream content, String filename);
}
