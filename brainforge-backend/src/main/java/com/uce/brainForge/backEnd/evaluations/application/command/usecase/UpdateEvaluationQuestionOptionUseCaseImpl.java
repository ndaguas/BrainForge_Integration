package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationQuestionOptionUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class UpdateEvaluationQuestionOptionUseCaseImpl implements UpdateEvaluationQuestionOptionUseCase {

    private final EvaluationQuestionRepository questionRepository;
    private final EvaluationQuestionOptionRepository optionRepository;

    public UpdateEvaluationQuestionOptionUseCaseImpl(EvaluationQuestionRepository questionRepository,
                                                     EvaluationQuestionOptionRepository optionRepository) {
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
    }

    @Override
    @Transactional
    public EvaluationQuestionOption execute(UUID evaluationId,
                                            UUID questionId,
                                            UUID optionId,
                                            String optionKey,
                                            String optionText,
                                            Boolean correct,
                                            Integer orderIndex) {
        EvaluationsCommandSupport.findQuestionInEvaluation(questionRepository, evaluationId, questionId);
        EvaluationQuestionOption existing = optionRepository.findById(optionId)
                .orElseThrow(() -> new ResourceNotFoundException("OPTION_NOT_FOUND", "Option not found: " + optionId));
        if (!existing.getQuestionId().equals(questionId)) {
            throw new BusinessRuleException("OPTION_NOT_IN_QUESTION", "Option does not belong to the specified question");
        }
        EvaluationQuestionOption updated = existing.updateDetails(optionKey, optionText, correct, orderIndex);
        EvaluationsCommandSupport.validateOptionUniqueness(optionRepository, updated, existing.getId());
        return optionRepository.save(updated);
    }
}
