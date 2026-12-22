package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAllowedStudent;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttempt;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationAttemptAnswer;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestion;
import com.uce.brainForge.backEnd.evaluations.domain.model.EvaluationQuestionOption;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAllowedStudentEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAllowedStudentId;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAttemptAnswerEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAttemptAnswerId;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAttemptEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationQuestionEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationQuestionOptionEntity;

public final class EvaluationsPersistenceMapper {

    private EvaluationsPersistenceMapper() {
    }

    public static Evaluation toDomain(EvaluationEntity e) {
        return Evaluation.builder()
                .id(e.getId())
                .moduleId(e.getModuleId())
                .title(e.getTitle())
                .instructions(e.getInstructions())
                .questions(CollectionUtils.mutableListOfMaps(e.getQuestions()))
                .passingScore(e.getPassingScore())
                .lockLabels(e.isLockLabels())
                .createdByUserId(e.getCreatedBy())
                .active(e.isActive())
                .maxAttempts(e.getMaxAttempts())
                .durationMinutes(e.getDurationMinutes())
                .revision(e.getRevision())
                .code(e.getCode())
                .accessCode(e.getAccessCode())
                .requireAccessCode(e.isRequireAccessCode())
                .pinCode(e.getPinCode())
                .closingDate(e.getClosingDate())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static EvaluationEntity toEntity(Evaluation d) {
        EvaluationEntity e = new EvaluationEntity();
        e.setId(d.getId());
        e.setModuleId(d.getModuleId());
        e.setTitle(d.getTitle());
        e.setInstructions(d.getInstructions());
        e.setQuestions(CollectionUtils.mutableListOfMaps(d.getQuestions()));
        e.setPassingScore(d.getPassingScore());
        e.setLockLabels(d.isLockLabels());
        e.setCreatedBy(d.getCreatedByUserId());
        e.setActive(d.isActive());
        e.setMaxAttempts(d.getMaxAttempts());
        e.setDurationMinutes(d.getDurationMinutes());
        e.setRevision(d.getRevision());
        e.setCode(d.getCode());
        e.setAccessCode(d.getAccessCode());
        e.setRequireAccessCode(d.isRequireAccessCode());
        e.setPinCode(d.getPinCode());
        e.setClosingDate(d.getClosingDate());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static EvaluationQuestion toDomain(EvaluationQuestionEntity e) {
        return EvaluationQuestion.builder()
                .id(e.getId())
                .evaluationId(e.getEvaluationId())
                .revision(e.getRevision())
                .questionKey(e.getQuestionKey())
                .prompt(e.getPrompt())
                .points(e.getPoints())
                .orderIndex(e.getOrderIndex())
                .metadata(CollectionUtils.mutableMap(e.getMetadata()))
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static EvaluationQuestionEntity toEntity(EvaluationQuestion d) {
        EvaluationQuestionEntity e = new EvaluationQuestionEntity();
        e.setId(d.getId());
        e.setEvaluationId(d.getEvaluationId());
        e.setRevision(d.getRevision());
        e.setQuestionKey(d.getQuestionKey());
        e.setPrompt(d.getPrompt());
        e.setPoints(d.getPoints());
        e.setOrderIndex(d.getOrderIndex());
        e.setMetadata(CollectionUtils.mutableMap(d.getMetadata()));
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static EvaluationQuestionOption toDomain(EvaluationQuestionOptionEntity e) {
        return EvaluationQuestionOption.builder()
                .id(e.getId())
                .questionId(e.getQuestionId())
                .optionKey(e.getOptionKey())
                .optionText(e.getOptionText())
                .correct(e.isCorrect())
                .orderIndex(e.getOrderIndex())
                .build();
    }

    public static EvaluationQuestionOptionEntity toEntity(EvaluationQuestionOption d) {
        EvaluationQuestionOptionEntity e = new EvaluationQuestionOptionEntity();
        e.setId(d.getId());
        e.setQuestionId(d.getQuestionId());
        e.setOptionKey(d.getOptionKey());
        e.setOptionText(d.getOptionText());
        e.setCorrect(d.isCorrect());
        e.setOrderIndex(d.getOrderIndex());
        return e;
    }

    public static EvaluationAllowedStudent toDomain(EvaluationAllowedStudentEntity e) {
        return EvaluationAllowedStudent.builder()
                .evaluationId(e.getId().getEvaluationId())
                .studentId(e.getId().getStudentId())
                .joinedAt(e.getJoinedAt())
                .build();
    }

    public static EvaluationAllowedStudentEntity toEntity(EvaluationAllowedStudent d) {
        EvaluationAllowedStudentEntity e = new EvaluationAllowedStudentEntity();
        e.setId(new EvaluationAllowedStudentId(d.getEvaluationId(), d.getStudentId()));
        e.setJoinedAt(d.getJoinedAt());
        return e;
    }

    public static EvaluationAttempt toDomain(EvaluationAttemptEntity e) {
        return EvaluationAttempt.builder()
                .id(e.getId())
                .evaluationId(e.getEvaluationId())
                .studentId(e.getStudentId())
                .attemptNumber(e.getAttemptNumber())
                .answers(CollectionUtils.mutableMap(e.getAnswers()))
                .questionSnapshot(CollectionUtils.mutableListOfMaps(e.getQuestionSnapshot()))
                .score(e.getScore())
                .correctCount(e.getCorrectCount())
                .totalCount(e.getTotalCount())
                .deliveryStatus(DeliveryStatus.fromDbValue(e.getEstadoEntrega()))
                .timeSpentSeconds(e.getTimeSpentSeconds())
                .startedAt(e.getStartedAt())
                .deadlineAt(e.getDeadlineAt())
                .completedAt(e.getCompletedAt())
                .build();
    }

    public static EvaluationAttemptEntity toEntity(EvaluationAttempt d) {
        EvaluationAttemptEntity e = new EvaluationAttemptEntity();
        e.setId(d.getId());
        e.setEvaluationId(d.getEvaluationId());
        e.setStudentId(d.getStudentId());
        e.setAttemptNumber(d.getAttemptNumber());
        e.setAnswers(CollectionUtils.mutableMap(d.getAnswers()));
        e.setQuestionSnapshot(CollectionUtils.mutableListOfMaps(d.getQuestionSnapshot()));
        e.setScore(d.getScore());
        e.setCorrectCount(d.getCorrectCount());
        e.setTotalCount(d.getTotalCount());
        e.setEstadoEntrega(d.getDeliveryStatus().toDbValue());
        e.setTimeSpentSeconds(d.getTimeSpentSeconds());
        e.setStartedAt(d.getStartedAt());
        e.setDeadlineAt(d.getDeadlineAt());
        e.setCompletedAt(d.getCompletedAt());
        return e;
    }

    public static EvaluationAttemptAnswer toDomain(EvaluationAttemptAnswerEntity e) {
        return EvaluationAttemptAnswer.builder()
                .attemptId(e.getId().getAttemptId())
                .questionId(e.getId().getQuestionId())
                .selectedOptionId(e.getSelectedOptionId())
                .correct(e.isCorrect())
                .pointsEarned(e.getPointsEarned())
                .answeredAt(e.getAnsweredAt())
                .build();
    }

    public static EvaluationAttemptAnswerEntity toEntity(EvaluationAttemptAnswer d) {
        EvaluationAttemptAnswerEntity e = new EvaluationAttemptAnswerEntity();
        e.setId(new EvaluationAttemptAnswerId(d.getAttemptId(), d.getQuestionId()));
        e.setSelectedOptionId(d.getSelectedOptionId());
        e.setCorrect(d.isCorrect());
        e.setPointsEarned(d.getPointsEarned());
        e.setAnsweredAt(d.getAnsweredAt());
        return e;
    }
}
