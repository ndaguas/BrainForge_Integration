package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceConflictException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

final class EvaluationsCommandSupport {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private EvaluationsCommandSupport() {
    }

    static EvaluationQuestion findQuestionInEvaluation(EvaluationQuestionRepository questionRepository,
                                                       UUID evaluationId,
                                                       UUID questionId) {
        EvaluationQuestion question = questionRepository.findById(questionId)
                .orElseThrow(() -> new ResourceNotFoundException("QUESTION_NOT_FOUND", "Question not found: " + questionId));
        if (!question.getEvaluationId().equals(evaluationId)) {
            throw new BusinessRuleException("QUESTION_NOT_IN_EVALUATION", "Question does not belong to the specified evaluation");
        }
        return question;
    }

    static void validateOptionUniqueness(EvaluationQuestionOptionRepository optionRepository,
                                         EvaluationQuestionOption candidate,
                                         UUID excludeId) {
        optionRepository.findByQuestionIdAndOptionKey(candidate.getQuestionId(), candidate.getOptionKey())
                .filter(other -> excludeId == null || !other.getId().equals(excludeId))
                .ifPresent(other -> {
                    throw new ResourceConflictException("OPTION_KEY_EXISTS",
                            "Option key '" + candidate.getOptionKey() + "' already exists for this question");
                });
        optionRepository.findByQuestionIdAndOrderIndex(candidate.getQuestionId(), candidate.getOrderIndex())
                .filter(other -> excludeId == null || !other.getId().equals(excludeId))
                .ifPresent(other -> {
                    throw new ResourceConflictException("OPTION_ORDER_EXISTS",
                            "Option orderIndex " + candidate.getOrderIndex() + " already exists for this question");
                });
    }

    static Evaluation validateStudentEligibility(EvaluationRepository evaluationRepository,
                                                 EvaluationAllowedStudentRepository allowedStudentRepository,
                                                 EvaluationExternalReferencePort externalRefPort,
                                                 UUID evaluationId,
                                                 UUID studentId) {
        Evaluation evaluation = evaluationRepository.findById(evaluationId)
                .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_NOT_FOUND",
                        "Evaluation not found: " + evaluationId));
        if (!evaluation.isActive()) {
            throw new BusinessRuleException("EVALUATION_INACTIVE", "Evaluation is not currently active");
        }
        if (evaluation.isClosed()) {
            throw new BusinessRuleException("EVALUATION_CLOSED", "Evaluation closing date has passed");
        }
        if (!externalRefPort.isModuleEnabledForStudent(evaluation.getModuleId(), studentId)) {
            throw new ForbiddenException("MODULE_ACCESS_DENIED", "You do not have active access to this module");
        }
        if (allowedStudentRepository.countByEvaluationId(evaluationId) > 0
                && !allowedStudentRepository.existsByEvaluationIdAndStudentId(evaluationId, studentId)) {
            throw new ForbiddenException("EVALUATION_NOT_ALLOWED", "You are not on the allowed list for this evaluation");
        }
        return evaluation;
    }

    static void ensureWithinMaxAttempts(EvaluationAttemptRepository attemptRepository,
                                        Evaluation evaluation,
                                        UUID studentId) {
        if (evaluation.getMaxAttempts() > 0) {
            long attemptsCount = attemptRepository.countByEvaluationIdAndStudentId(evaluation.getId(), studentId);
            if (attemptsCount >= evaluation.getMaxAttempts()) {
                throw new BusinessRuleException("MAX_ATTEMPTS_REACHED",
                        "Maximum number of attempts (" + evaluation.getMaxAttempts() + ") reached");
            }
        }
    }

    static List<Map<String, Object>> buildQuestionSnapshot(Evaluation evaluation,
                                                           EvaluationQuestionRepository questionRepository,
                                                           EvaluationQuestionOptionRepository optionRepository) {
        List<EvaluationQuestion> normalized = questionRepository
                .findByEvaluationIdAndRevision(evaluation.getId(), evaluation.getRevision());
        if (normalized.isEmpty()) {
            return evaluation.getQuestions();
        }
        List<UUID> qIds = normalized.stream().map(EvaluationQuestion::getId).toList();
        Map<UUID, List<EvaluationQuestionOption>> optionsByQuestion = optionRepository.findByQuestionIdIn(qIds)
                .stream()
                .collect(Collectors.groupingBy(EvaluationQuestionOption::getQuestionId));

        List<Map<String, Object>> snapshot = new ArrayList<>(normalized.size());
        for (EvaluationQuestion q : normalized) {
            Map<String, Object> qMap = new LinkedHashMap<>();
            qMap.put("questionId", q.getId().toString());
            qMap.put("questionKey", q.getQuestionKey());
            qMap.put("prompt", q.getPrompt());
            qMap.put("points", q.getPoints());
            qMap.put("orderIndex", q.getOrderIndex());
            List<Map<String, Object>> optMaps = optionsByQuestion.getOrDefault(q.getId(), List.of())
                    .stream()
                    .map(opt -> {
                        Map<String, Object> m = new LinkedHashMap<>();
                        m.put("optionId", opt.getId().toString());
                        m.put("optionKey", opt.getOptionKey());
                        m.put("optionText", opt.getOptionText());
                        m.put("isCorrect", opt.isCorrect());
                        m.put("orderIndex", opt.getOrderIndex());
                        return m;
                    })
                    .toList();
            qMap.put("options", optMaps);
            snapshot.add(qMap);
        }
        return snapshot;
    }

    static BigDecimal normalizeToPercentage(BigDecimal earned, BigDecimal total) {
        if (total.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal pct = earned.multiply(HUNDRED).divide(total, 2, RoundingMode.HALF_UP);
        if (pct.compareTo(HUNDRED) > 0) {
            return HUNDRED.setScale(2, RoundingMode.HALF_UP);
        }
        if (pct.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return pct;
    }
}
