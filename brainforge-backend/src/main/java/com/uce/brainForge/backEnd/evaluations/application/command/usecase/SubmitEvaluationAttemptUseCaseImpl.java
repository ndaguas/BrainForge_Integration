package com.uce.brainForge.backEnd.evaluations.application.command.usecase;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.SubmitEvaluationAttemptCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.SubmitEvaluationAttemptUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.out.EvaluationExternalReferencePort;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttemptAnswer;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAllowedStudentRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptAnswerRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationAttemptRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionOptionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationQuestionRepository;
import com.uce.brainForge.backEnd.evaluations.domain.repository.EvaluationRepository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class SubmitEvaluationAttemptUseCaseImpl implements SubmitEvaluationAttemptUseCase {

    private final EvaluationRepository evaluationRepository;
    private final EvaluationQuestionRepository questionRepository;
    private final EvaluationQuestionOptionRepository optionRepository;
    private final EvaluationAllowedStudentRepository allowedStudentRepository;
    private final EvaluationAttemptRepository attemptRepository;
    private final EvaluationAttemptAnswerRepository attemptAnswerRepository;
    private final EvaluationExternalReferencePort externalRefPort;

    public SubmitEvaluationAttemptUseCaseImpl(EvaluationRepository evaluationRepository,
                                              EvaluationQuestionRepository questionRepository,
                                              EvaluationQuestionOptionRepository optionRepository,
                                              EvaluationAllowedStudentRepository allowedStudentRepository,
                                              EvaluationAttemptRepository attemptRepository,
                                              EvaluationAttemptAnswerRepository attemptAnswerRepository,
                                              EvaluationExternalReferencePort externalRefPort) {
        this.evaluationRepository = evaluationRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.allowedStudentRepository = allowedStudentRepository;
        this.attemptRepository = attemptRepository;
        this.attemptAnswerRepository = attemptAnswerRepository;
        this.externalRefPort = externalRefPort;
    }

    @Override
    @Transactional
    public EvaluationAttempt execute(SubmitEvaluationAttemptCommand command) {
        Evaluation evaluation = EvaluationsCommandSupport.validateStudentEligibility(
                evaluationRepository, allowedStudentRepository, externalRefPort,
                command.evaluationId(), command.studentId());
        EvaluationAttempt attempt = resolveAttemptForSubmission(evaluation, command);

        if (attempt.isPastDeadline()) {
            throw new BusinessRuleException("ATTEMPT_DEADLINE_EXCEEDED", "Evaluation attempt deadline has passed");
        }

        List<EvaluationQuestion> normalizedQuestions = questionRepository
                .findByEvaluationIdAndRevision(evaluation.getId(), evaluation.getRevision());

        if (!normalizedQuestions.isEmpty()) {
            return gradeNormalizedAttempt(attempt, normalizedQuestions, command);
        }
        return gradeJsonQuestionsAttempt(attempt, evaluation, command);
    }

    private EvaluationAttempt resolveAttemptForSubmission(Evaluation evaluation, SubmitEvaluationAttemptCommand command) {
        if (command.attemptId() != null) {
            EvaluationAttempt existing = attemptRepository.findById(command.attemptId())
                    .orElseThrow(() -> new ResourceNotFoundException("EVALUATION_ATTEMPT_NOT_FOUND",
                            "Evaluation attempt not found: " + command.attemptId()));
            if (!existing.getStudentId().equals(command.studentId())
                    || !existing.getEvaluationId().equals(command.evaluationId())) {
                throw new ForbiddenException("ATTEMPT_FORBIDDEN", "Attempt does not belong to this student or evaluation");
            }
            return existing;
        }
        var pending = attemptRepository.findPendingByEvaluationIdAndStudentId(command.evaluationId(), command.studentId());
        if (pending.isPresent()) {
            return pending.get();
        }
        EvaluationsCommandSupport.ensureWithinMaxAttempts(attemptRepository, evaluation, command.studentId());
        int nextAttemptNumber = attemptRepository.findMaxAttemptNumber(command.evaluationId(), command.studentId()) + 1;
        List<Map<String, Object>> snapshot = EvaluationsCommandSupport.buildQuestionSnapshot(
                evaluation, questionRepository, optionRepository);
        return attemptRepository.save(EvaluationAttempt.startPending(
                evaluation.getId(), command.studentId(), nextAttemptNumber,
                evaluation.getDurationMinutes(), evaluation.getClosingDate(), snapshot
        ));
    }

    private EvaluationAttempt gradeNormalizedAttempt(EvaluationAttempt attempt,
                                                     List<EvaluationQuestion> questions,
                                                     SubmitEvaluationAttemptCommand command) {
        List<UUID> questionIds = questions.stream().map(EvaluationQuestion::getId).toList();
        Map<UUID, List<EvaluationQuestionOption>> optionsByQuestion = optionRepository.findByQuestionIdIn(questionIds)
                .stream()
                .collect(Collectors.groupingBy(EvaluationQuestionOption::getQuestionId));

        Map<String, Object> rawAnswers = mergeAnswers(attempt.getAnswers(), command.answers());
        Map<UUID, UUID> optionSelections = command.selectedOptionByQuestionId() != null
                ? command.selectedOptionByQuestionId()
                : Map.of();

        BigDecimal totalPossiblePoints = BigDecimal.ZERO;
        BigDecimal earnedPoints = BigDecimal.ZERO;
        int correctCount = 0;
        List<EvaluationAttemptAnswer> answerRows = new ArrayList<>(questions.size());

        for (EvaluationQuestion question : questions) {
            totalPossiblePoints = totalPossiblePoints.add(question.getPoints());
            List<EvaluationQuestionOption> options = optionsByQuestion.getOrDefault(question.getId(), List.of());

            EvaluationQuestionOption chosen = resolveSelectedOption(question, options, optionSelections, rawAnswers);
            boolean isCorrect = chosen != null && chosen.isCorrect();
            BigDecimal points = isCorrect ? question.getPoints() : BigDecimal.ZERO;
            if (isCorrect) {
                correctCount++;
                earnedPoints = earnedPoints.add(points);
            }
            answerRows.add(EvaluationAttemptAnswer.create(
                    attempt.getId(), question.getId(), chosen != null ? chosen.getId() : null, isCorrect, points
            ));
        }

        BigDecimal normalizedScore = EvaluationsCommandSupport.normalizeToPercentage(earnedPoints, totalPossiblePoints);
        EvaluationAttempt savedAttempt = attemptRepository.save(
                attempt.submit(rawAnswers, normalizedScore, correctCount, questions.size())
        );
        attemptAnswerRepository.saveAll(answerRows);
        return savedAttempt;
    }

    private EvaluationQuestionOption resolveSelectedOption(EvaluationQuestion question,
                                                           List<EvaluationQuestionOption> options,
                                                           Map<UUID, UUID> optionSelections,
                                                           Map<String, Object> rawAnswers) {
        UUID selectedId = optionSelections.get(question.getId());
        if (selectedId != null) {
            return options.stream().filter(o -> o.getId().equals(selectedId)).findFirst().orElse(null);
        }
        Object rawValue = rawAnswers.get(question.getId().toString());
        if (rawValue == null && question.getQuestionKey() != null) {
            rawValue = rawAnswers.get(question.getQuestionKey());
        }
        if (rawValue == null) {
            return null;
        }
        String text = rawValue.toString().trim();
        return options.stream()
                .filter(o -> o.getId().toString().equals(text)
                        || o.getOptionKey().equalsIgnoreCase(text)
                        || o.getOptionText().equalsIgnoreCase(text))
                .findFirst()
                .orElse(null);
    }

    private EvaluationAttempt gradeJsonQuestionsAttempt(EvaluationAttempt attempt,
                                                        Evaluation evaluation,
                                                        SubmitEvaluationAttemptCommand command) {
        List<Map<String, Object>> questions = !attempt.getQuestionSnapshot().isEmpty()
                ? attempt.getQuestionSnapshot()
                : evaluation.getQuestions();
        Map<String, Object> rawAnswers = mergeAnswers(attempt.getAnswers(), command.answers());

        BigDecimal totalPossiblePoints = BigDecimal.ZERO;
        BigDecimal earnedPoints = BigDecimal.ZERO;
        int correctCount = 0;

        for (int i = 0; i < questions.size(); i++) {
            Map<String, Object> q = questions.get(i);
            String key = extractQuestionKey(q, i);
            BigDecimal points = extractPoints(q);
            totalPossiblePoints = totalPossiblePoints.add(points);

            Object studentAnswer = rawAnswers.get(key);
            Object expected = extractExpectedAnswer(q);
            if (studentAnswer != null && expected != null
                    && studentAnswer.toString().trim().equalsIgnoreCase(expected.toString().trim())) {
                correctCount++;
                earnedPoints = earnedPoints.add(points);
            }
        }

        BigDecimal normalizedScore = EvaluationsCommandSupport.normalizeToPercentage(earnedPoints, totalPossiblePoints);
        return attemptRepository.save(attempt.submit(rawAnswers, normalizedScore, correctCount, questions.size()));
    }

    private String extractQuestionKey(Map<String, Object> q, int index) {
        Object key = q.get("questionKey");
        if (key == null) {
            key = q.get("id");
        }
        return key != null ? key.toString() : "q_" + (index + 1);
    }

    private BigDecimal extractPoints(Map<String, Object> q) {
        Object raw = q.get("points");
        if (raw instanceof Number num) {
            BigDecimal val = BigDecimal.valueOf(num.doubleValue());
            return val.compareTo(BigDecimal.ZERO) > 0 ? val : BigDecimal.ONE;
        }
        if (raw instanceof String s) {
            try {
                BigDecimal val = new BigDecimal(s.trim());
                return val.compareTo(BigDecimal.ZERO) > 0 ? val : BigDecimal.ONE;
            } catch (NumberFormatException ignored) {
                return BigDecimal.ONE;
            }
        }
        return BigDecimal.ONE;
    }

    private Object extractExpectedAnswer(Map<String, Object> q) {
        Object direct = q.get("correctAnswer");
        if (direct != null) {
            return direct;
        }
        direct = q.get("correct_answer");
        if (direct != null) {
            return direct;
        }
        Object optionsObj = q.get("options");
        if (optionsObj instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map && Boolean.TRUE.equals(map.get("isCorrect"))) {
                    Object key = map.get("optionKey");
                    return key != null ? key : map.get("optionText");
                }
            }
        }
        return null;
    }

    private Map<String, Object> mergeAnswers(Map<String, Object> saved, Map<String, Object> incoming) {
        Map<String, Object> merged = new java.util.LinkedHashMap<>();
        if (saved != null) {
            merged.putAll(saved);
        }
        if (incoming != null) {
            merged.putAll(incoming);
        }
        return merged;
    }
}
