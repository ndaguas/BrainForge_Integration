package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.GradeEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.GradeEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttemptAnswer;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptAnswerRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class GradeEvaluationQuestionUseCaseImpl implements GradeEvaluationQuestionUseCase {

    private final EvaluationAttemptRepository attemptRepository;
    private final EvaluationAttemptAnswerRepository attemptAnswerRepository;
    private final EvaluationRepository evaluationRepository;
    private final EvaluationQuestionRepository questionRepository;

    public GradeEvaluationQuestionUseCaseImpl(EvaluationAttemptRepository attemptRepository,
                                              EvaluationAttemptAnswerRepository attemptAnswerRepository,
                                              EvaluationRepository evaluationRepository,
                                              EvaluationQuestionRepository questionRepository) {
        this.attemptRepository = attemptRepository;
        this.attemptAnswerRepository = attemptAnswerRepository;
        this.evaluationRepository = evaluationRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    @Transactional
    public EvaluationAttempt execute(GradeEvaluationQuestionCommand command) {
        EvaluationAttempt attempt = attemptRepository.findById(command.attemptId())
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_ATTEMPT_NOT_FOUND",
                        "Evaluation attempt not found: " + command.attemptId()));
        if (!attempt.getDeliveryStatus().isTerminal()) {
            throw new BusinessRuleException("ATTEMPT_NOT_SUBMITTED",
                    "Questions can only be graded after the evaluation attempt has been submitted");
        }
        EvaluationQuestion question = questionRepository.findById(command.questionId())
                .orElseThrow(() -> new ResourceNotFoundException("QUESTION_NOT_FOUND",
                        "Evaluation question not found: " + command.questionId()));
        if (!question.getEvaluationId().equals(attempt.getEvaluationId())) {
            throw new BusinessRuleException("QUESTION_NOT_IN_EVALUATION",
                    "Question does not belong to this attempt's evaluation");
        }

        boolean isCorrect = Boolean.TRUE.equals(command.correct());
        BigDecimal earnedPoints = command.pointsEarned() != null
                ? command.pointsEarned().min(question.getPoints()).max(BigDecimal.ZERO)
                : (isCorrect ? question.getPoints() : BigDecimal.ZERO);

        List<EvaluationAttemptAnswer> existingAnswers = attemptAnswerRepository.findByAttemptId(attempt.getId());
        Map<UUID, EvaluationAttemptAnswer> byQuestion = new LinkedHashMap<>();
        for (EvaluationAttemptAnswer ans : existingAnswers) {
            byQuestion.put(ans.getQuestionId(), ans);
        }
        UUID existingOptionId = byQuestion.containsKey(question.getId())
                ? byQuestion.get(question.getId()).getSelectedOptionId()
                : null;
        byQuestion.put(question.getId(), EvaluationAttemptAnswer.create(
                attempt.getId(), question.getId(), existingOptionId, isCorrect, earnedPoints));

        List<EvaluationAttemptAnswer> updatedAnswers = new ArrayList<>(byQuestion.values());
        attemptAnswerRepository.saveAll(updatedAnswers);

        Evaluation evaluation = evaluationRepository.findById(attempt.getEvaluationId())
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_NOT_FOUND",
                        "Evaluation not found: " + attempt.getEvaluationId()));
        List<EvaluationQuestion> allQuestions = questionRepository
                .findByEvaluationIdAndRevision(evaluation.getId(), evaluation.getRevision());

        BigDecimal totalPossible = BigDecimal.ZERO;
        BigDecimal totalEarned = BigDecimal.ZERO;
        int correctCount = 0;

        for (EvaluationQuestion q : allQuestions) {
            totalPossible = totalPossible.add(q.getPoints());
            EvaluationAttemptAnswer ans = byQuestion.get(q.getId());
            if (ans != null) {
                totalEarned = totalEarned.add(ans.getPointsEarned());
                if (ans.isCorrect()) {
                    correctCount++;
                }
            }
        }
        int totalCount = Math.max(allQuestions.size(), updatedAnswers.size());
        BigDecimal normalizedScore = EvaluationsCommandSupport.normalizeToPercentage(totalEarned, totalPossible);

        return attemptRepository.save(attempt.gradeByTeacher(normalizedScore, correctCount, totalCount));
    }
}
