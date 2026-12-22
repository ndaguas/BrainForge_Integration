package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;
import com.uce.brainForge.backEnd.learning.domain.model.Practice;
import com.uce.brainForge.backEnd.learning.domain.model.PracticeAccess;
import com.uce.brainForge.backEnd.learning.domain.model.ProgressStatus;
import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.ActivityAttemptEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.ActivityEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.PracticeAccessEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.PracticeEntity;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.UserProgressEntity;

public final class LearningPersistenceMapper {

    private LearningPersistenceMapper() {
    }

    public static Activity toDomain(ActivityEntity e) {
        return Activity.builder()
                .id(e.getId())
                .moduleId(e.getModuleId())
                .title(e.getTitle())
                .instructions(e.getInstructions())
                .questions(CollectionUtils.mutableListOfMaps(e.getQuestions()))
                .orderIndex(e.getOrderIndex())
                .durationMinutes(e.getDurationMinutes())
                .closingDate(e.getClosingDate())
                .maxAttempts(e.getMaxAttempts())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static ActivityEntity toEntity(Activity d) {
        ActivityEntity e = new ActivityEntity();
        e.setId(d.getId());
        e.setModuleId(d.getModuleId());
        e.setTitle(d.getTitle());
        e.setInstructions(d.getInstructions());
        e.setQuestions(CollectionUtils.mutableListOfMaps(d.getQuestions()));
        e.setOrderIndex(d.getOrderIndex());
        e.setDurationMinutes(d.getDurationMinutes());
        e.setClosingDate(d.getClosingDate());
        e.setMaxAttempts(d.getMaxAttempts());
        e.setActive(d.isActive());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static ActivityAttempt toDomain(ActivityAttemptEntity e) {
        return ActivityAttempt.builder()
                .id(e.getId())
                .activityId(e.getActivityId())
                .studentId(e.getStudentId())
                .attemptNumber(e.getAttemptNumber())
                .progressData(CollectionUtils.mutableMap(e.getProgressData()))
                .deliveryStatus(DeliveryStatus.fromDbValue(e.getEstadoEntrega()))
                .maxAttempts(e.getMaxAttempts())
                .score(e.getScore())
                .correctCount(e.getCorrectCount())
                .totalCount(e.getTotalCount())
                .startedAt(e.getStartedAt())
                .completedAt(e.getCompletedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static ActivityAttemptEntity toEntity(ActivityAttempt d) {
        ActivityAttemptEntity e = new ActivityAttemptEntity();
        e.setId(d.getId());
        e.setActivityId(d.getActivityId());
        e.setStudentId(d.getStudentId());
        e.setAttemptNumber(d.getAttemptNumber());
        e.setProgressData(CollectionUtils.mutableMap(d.getProgressData()));
        e.setEstadoEntrega(d.getDeliveryStatus().toDbValue());
        e.setMaxAttempts(d.getMaxAttempts());
        e.setScore(d.getScore());
        e.setCorrectCount(d.getCorrectCount());
        e.setTotalCount(d.getTotalCount());
        e.setStartedAt(d.getStartedAt());
        e.setCompletedAt(d.getCompletedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static Practice toDomain(PracticeEntity e) {
        return Practice.builder()
                .id(e.getId())
                .moduleId(e.getModuleId())
                .title(e.getTitle())
                .description(e.getDescription())
                .practiceType(e.getPracticeType())
                .aiModelId(e.getAiModelId())
                .instructions(e.getInstructions())
                .content(CollectionUtils.mutableMap(e.getContent()))
                .orderIndex(e.getOrderIndex())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static PracticeEntity toEntity(Practice d) {
        PracticeEntity e = new PracticeEntity();
        e.setId(d.getId());
        e.setModuleId(d.getModuleId());
        e.setTitle(d.getTitle());
        e.setDescription(d.getDescription());
        e.setPracticeType(d.getPracticeType());
        e.setAiModelId(d.getAiModelId());
        e.setInstructions(d.getInstructions());
        e.setContent(CollectionUtils.mutableMap(d.getContent()));
        e.setOrderIndex(d.getOrderIndex());
        e.setActive(d.isActive());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static PracticeAccess toDomain(PracticeAccessEntity e) {
        return PracticeAccess.builder()
                .id(e.getId())
                .practiceId(e.getPracticeId())
                .studentId(e.getStudentId())
                .enabled(e.isEnabled())
                .enabledByUserId(e.getEnabledBy())
                .enabledAt(e.getEnabledAt())
                .disabledAt(e.getDisabledAt())
                .expiresAt(e.getExpiresAt())
                .notes(e.getNotes())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static PracticeAccessEntity toEntity(PracticeAccess d) {
        PracticeAccessEntity e = new PracticeAccessEntity();
        e.setId(d.getId());
        e.setPracticeId(d.getPracticeId());
        e.setStudentId(d.getStudentId());
        e.setEnabled(d.isEnabled());
        e.setEnabledBy(d.getEnabledByUserId());
        e.setEnabledAt(d.getEnabledAt());
        e.setDisabledAt(d.getDisabledAt());
        e.setExpiresAt(d.getExpiresAt());
        e.setNotes(d.getNotes());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static UserProgress toDomain(UserProgressEntity e) {
        return UserProgress.builder()
                .id(e.getId())
                .studentId(e.getStudentId())
                .activityId(e.getActivityId())
                .status(ProgressStatus.fromDbValue(e.getStatus()))
                .progressPct(e.getProgressPct())
                .lastAccessedAt(e.getLastAccessedAt())
                .completedAt(e.getCompletedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static UserProgressEntity toEntity(UserProgress d) {
        UserProgressEntity e = new UserProgressEntity();
        e.setId(d.getId());
        e.setStudentId(d.getStudentId());
        e.setActivityId(d.getActivityId());
        e.setStatus(d.getStatus().toDbValue());
        e.setProgressPct(d.getProgressPct());
        e.setLastAccessedAt(d.getLastAccessedAt());
        e.setCompletedAt(d.getCompletedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }
}
