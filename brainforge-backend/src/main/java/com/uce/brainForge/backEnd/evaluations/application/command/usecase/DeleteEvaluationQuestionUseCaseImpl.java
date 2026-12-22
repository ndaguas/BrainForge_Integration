package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class DeleteEvaluationQuestionUseCaseImpl implements DeleteEvaluationQuestionUseCase {

    private final EvaluationQuestionRepository questionRepository;

    public DeleteEvaluationQuestionUseCaseImpl(EvaluationQuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @Override
    @Transactional
    public void execute(UUID evaluationId, UUID questionId) {
        EvaluationsCommandSupport.findQuestionInEvaluation(questionRepository, evaluationId, questionId);
        questionRepository.deleteById(questionId);
    }
}
