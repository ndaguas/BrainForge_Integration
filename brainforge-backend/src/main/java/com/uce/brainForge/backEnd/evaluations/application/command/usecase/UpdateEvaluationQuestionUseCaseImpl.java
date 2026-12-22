package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.UpdateEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import org.springframework.transaction.annotation.Transactional;

public class UpdateEvaluationQuestionUseCaseImpl implements UpdateEvaluationQuestionUseCase {

    private final EvaluationQuestionRepository questionRepository;

    public UpdateEvaluationQuestionUseCaseImpl(EvaluationQuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    @Override
    @Transactional
    public EvaluationQuestion execute(UpdateEvaluationQuestionCommand command) {
        EvaluationQuestion existing = EvaluationsCommandSupport.findQuestionInEvaluation(
                questionRepository, command.evaluationId(), command.questionId());
        EvaluationQuestion updated = existing.updateDetails(
                command.questionKey(), command.prompt(), command.points(), command.orderIndex(), command.metadata()
        );
        questionRepository.findByEvaluationIdAndRevisionAndOrderIndex(
                existing.getEvaluationId(), existing.getRevision(), updated.getOrderIndex())
                .filter(other -> !other.getId().equals(existing.getId()))
                .ifPresent(other -> {
                    throw new ResourceConflictException("QUESTION_ORDER_EXISTS",
                            "A question with orderIndex " + updated.getOrderIndex() + " already exists for this revision");
                });
        return questionRepository.save(updated);
    }
}
