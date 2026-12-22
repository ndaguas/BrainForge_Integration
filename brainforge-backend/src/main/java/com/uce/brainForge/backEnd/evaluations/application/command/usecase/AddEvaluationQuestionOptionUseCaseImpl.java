package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.evaluations.application.command.port.in.AddEvaluationQuestionOptionUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class AddEvaluationQuestionOptionUseCaseImpl implements AddEvaluationQuestionOptionUseCase {

    private final EvaluationQuestionRepository questionRepository;
    private final EvaluationQuestionOptionRepository optionRepository;

    public AddEvaluationQuestionOptionUseCaseImpl(EvaluationQuestionRepository questionRepository,
                                                  EvaluationQuestionOptionRepository optionRepository) {
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
    }

    @Override
    @Transactional
    public EvaluationQuestionOption execute(UUID evaluationId,
                                            UUID questionId,
                                            String optionKey,
                                            String optionText,
                                            boolean correct,
                                            Integer orderIndex) {
        EvaluationsCommandSupport.findQuestionInEvaluation(questionRepository, evaluationId, questionId);
        EvaluationQuestionOption candidate = EvaluationQuestionOption.createNew(
                questionId, optionKey, optionText, correct, orderIndex
        );
        EvaluationsCommandSupport.validateOptionUniqueness(optionRepository, candidate, null);
        return optionRepository.save(candidate);
    }
}
