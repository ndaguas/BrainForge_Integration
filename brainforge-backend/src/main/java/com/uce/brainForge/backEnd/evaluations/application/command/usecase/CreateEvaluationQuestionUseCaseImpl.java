package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.CreateEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.CreateEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

public class CreateEvaluationQuestionUseCaseImpl implements CreateEvaluationQuestionUseCase {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationQuestionRepository questionRepository;
    private final EvaluationQuestionOptionRepository optionRepository;

    public CreateEvaluationQuestionUseCaseImpl(EvaluationRepository evaluationRepository,
                                               EvaluationQuestionRepository questionRepository,
                                               EvaluationQuestionOptionRepository optionRepository) {
        this.evaluationRepository = evaluationRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
    }

    @Override
    @Transactional
    public EvaluationQuestion execute(CreateEvaluationQuestionCommand command) {
        Evaluation evaluation = evaluationRepository.findById(command.evaluationId())
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_NOT_FOUND",
                        "Evaluation not found: " + command.evaluationId()));
        EvaluationQuestion candidate = EvaluationQuestion.createNew(
                evaluation.getId(), evaluation.getRevision(), command.questionKey(),
                command.prompt(), command.points(), command.orderIndex(), command.metadata()
        );
        questionRepository.findByEvaluationIdAndRevisionAndOrderIndex(
                evaluation.getId(), evaluation.getRevision(), candidate.getOrderIndex())
                .ifPresent(existing -> {
                    throw new ResourceConflictException("QUESTION_ORDER_EXISTS",
                            "A question with orderIndex " + candidate.getOrderIndex() + " already exists for this revision");
                });
        EvaluationQuestion saved = questionRepository.save(candidate);

        if (command.options() != null && !command.options().isEmpty()) {
            List<EvaluationQuestionOption> options = new ArrayList<>(command.options().size());
            for (int i = 0; i < command.options().size(); i++) {
                var opt = command.options().get(i);
                int idx = opt.orderIndex() != null ? opt.orderIndex() : i;
                options.add(EvaluationQuestionOption.createNew(
                        saved.getId(), opt.optionKey(), opt.optionText(), opt.correct(), idx
                ));
            }
            optionRepository.saveAll(options);
        }
        return saved;
    }
}
