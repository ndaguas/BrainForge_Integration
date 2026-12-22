package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAllowedStudentView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptAnswerView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAttemptView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationQuestionOptionView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationQuestionView;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.out.EvaluationReadPort;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAllowedStudentId;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationAttemptEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationQuestionEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity.EvaluationQuestionOptionEntity;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationAllowedStudentJpaRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationAttemptAnswerJpaRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationAttemptJpaRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationQuestionOptionJpaRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationQuestionJpaRepository;
import com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.repository.EvaluationJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class EvaluationQueryAdapter implements EvaluationReadPort {

    private final EvaluationJpaRepository evaluationRepo;
    private final EvaluationQuestionJpaRepository questionRepo;
    private final EvaluationQuestionOptionJpaRepository optionRepo;
    private final EvaluationAllowedStudentJpaRepository allowedStudentRepo;
    private final EvaluationAttemptJpaRepository attemptRepo;
    private final EvaluationAttemptAnswerJpaRepository attemptAnswerRepo;

    public EvaluationQueryAdapter(EvaluationJpaRepository evaluationRepo,
                                           EvaluationQuestionJpaRepository questionRepo,
                                           EvaluationQuestionOptionJpaRepository optionRepo,
                                           EvaluationAllowedStudentJpaRepository allowedStudentRepo,
                                           EvaluationAttemptJpaRepository attemptRepo,
                                           EvaluationAttemptAnswerJpaRepository attemptAnswerRepo) {
        this.evaluationRepo = evaluationRepo;
        this.questionRepo = questionRepo;
        this.optionRepo = optionRepo;
        this.allowedStudentRepo = allowedStudentRepo;
        this.attemptRepo = attemptRepo;
        this.attemptAnswerRepo = attemptAnswerRepo;
    }

    @Override
    public Optional<EvaluationView> findEvaluationById(UUID id) {
        return evaluationRepo.findById(id).map(this::toEvaluationView);
    }

    @Override
    public Optional<EvaluationView> findEvaluationByCode(String code) {
        return evaluationRepo.findByCode(code).map(this::toEvaluationView);
    }

    @Override
    public List<EvaluationView> findEvaluationsByModuleId(UUID moduleId) {
        return evaluationRepo.findByModuleIdOrderByCreatedAtDesc(moduleId).stream().map(this::toEvaluationView).toList();
    }

    @Override
    public PageResult<EvaluationView> findEvaluationsFiltered(UUID moduleId,
                                                              UUID courseId,
                                                              Boolean active,
                                                              String query,
                                                              PageQuery pageQuery) {
        String pattern = (query != null && !query.isBlank())
                ? "%" + query.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
        Page<EvaluationEntity> page = evaluationRepo.findFiltered(
                moduleId, courseId, active, pattern, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toEvaluationView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public List<EvaluationQuestionView> findQuestionsByEvaluation(UUID evaluationId, Integer revision) {
        int rev = revision != null ? revision : 1;
        List<EvaluationQuestionEntity> questions = questionRepo
                .findByEvaluationIdAndRevisionOrderByOrderIndexAsc(evaluationId, rev);
        if (questions.isEmpty()) {
            return List.of();
        }
        List<UUID> qIds = questions.stream().map(EvaluationQuestionEntity::getId).toList();
        Map<UUID, List<EvaluationQuestionOptionView>> optionsByQuestion = optionRepo
                .findByQuestionIdInOrderByOrderIndexAsc(qIds)
                .stream()
                .collect(Collectors.groupingBy(
                        EvaluationQuestionOptionEntity::getQuestionId,
                        Collectors.mapping(this::toOptionView, Collectors.toList())
                ));
        return questions.stream().map(q -> new EvaluationQuestionView(
                q.getId(), q.getEvaluationId(), q.getRevision(), q.getQuestionKey(),
                q.getPrompt(), q.getPoints(), q.getOrderIndex(),
                CollectionUtils.unmodifiableMap(q.getMetadata()),
                optionsByQuestion.getOrDefault(q.getId(), List.of()),
                q.getCreatedAt(), q.getUpdatedAt()
        )).toList();
    }

    @Override
    public List<EvaluationAllowedStudentView> findAllowedStudents(UUID evaluationId) {
        return allowedStudentRepo.findByEvaluationId(evaluationId).stream()
                .map(e -> new EvaluationAllowedStudentView(
                        e.getId().getEvaluationId(), e.getId().getStudentId(), e.getJoinedAt()))
                .toList();
    }

    @Override
    public long countAllowedStudents(UUID evaluationId) {
        return allowedStudentRepo.countByEvaluationId(evaluationId);
    }

    @Override
    public boolean isStudentAllowed(UUID evaluationId, UUID studentId) {
        return allowedStudentRepo.existsById(new EvaluationAllowedStudentId(evaluationId, studentId));
    }

    @Override
    public Optional<EvaluationAttemptView> findAttemptById(UUID attemptId) {
        return attemptRepo.findById(attemptId).map(this::toAttemptView);
    }

    @Override
    public List<EvaluationAttemptView> findAttemptsByEvaluationId(UUID evaluationId) {
        return attemptRepo.findByEvaluationIdOrderByStartedAtDesc(evaluationId)
                .stream().map(this::toAttemptView).toList();
    }

    @Override
    public List<EvaluationAttemptView> findAttemptsByEvaluationAndStudent(UUID evaluationId, UUID studentId) {
        return attemptRepo.findByEvaluationIdAndStudentIdOrderByAttemptNumberAsc(evaluationId, studentId)
                .stream().map(this::toAttemptView).toList();
    }

    @Override
    public PageResult<EvaluationAttemptView> findAttemptsFiltered(UUID evaluationId,
                                                                  UUID courseId,
                                                                  UUID studentId,
                                                                  String status,
                                                                  PageQuery pageQuery) {
        Page<EvaluationAttemptEntity> page = attemptRepo.findFiltered(
                evaluationId, courseId, studentId, status, PageRequest.of(pageQuery.page(), pageQuery.size()));
        return PageResult.of(page.getContent().stream().map(this::toAttemptView).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements());
    }

    @Override
    public List<EvaluationAttemptAnswerView> findAttemptAnswers(UUID attemptId) {
        return attemptAnswerRepo.findByAttemptId(attemptId).stream()
                .map(a -> new EvaluationAttemptAnswerView(
                        a.getId().getAttemptId(), a.getId().getQuestionId(),
                        a.getSelectedOptionId(), a.isCorrect(), a.getPointsEarned(), a.getAnsweredAt()))
                .toList();
    }

    private EvaluationView toEvaluationView(EvaluationEntity e) {
        return new EvaluationView(
                e.getId(), e.getModuleId(), e.getTitle(), e.getInstructions(),
                CollectionUtils.unmodifiableListOfMaps(e.getQuestions()),
                e.getPassingScore(), e.isLockLabels(), e.getCreatedBy(), e.isActive(),
                e.getMaxAttempts(), e.getDurationMinutes(), e.getRevision(),
                e.getCode(), e.getAccessCode(), e.isRequireAccessCode(), e.getPinCode(),
                e.getClosingDate(), e.getCreatedAt(), e.getUpdatedAt()
        );
    }

    private EvaluationQuestionOptionView toOptionView(EvaluationQuestionOptionEntity o) {
        return new EvaluationQuestionOptionView(
                o.getId(), o.getQuestionId(), o.getOptionKey(), o.getOptionText(),
                o.isCorrect(), o.getOrderIndex()
        );
    }

    private EvaluationAttemptView toAttemptView(EvaluationAttemptEntity a) {
        return new EvaluationAttemptView(
                a.getId(), a.getEvaluationId(), a.getStudentId(), a.getAttemptNumber(),
                CollectionUtils.unmodifiableMap(a.getAnswers()),
                CollectionUtils.unmodifiableListOfMaps(a.getQuestionSnapshot()),
                a.getScore(), a.getCorrectCount(), a.getTotalCount(),
                DeliveryStatus.fromDbValue(a.getEstadoEntrega()),
                a.getTimeSpentSeconds(), a.getStartedAt(), a.getDeadlineAt(), a.getCompletedAt()
        );
    }
}
