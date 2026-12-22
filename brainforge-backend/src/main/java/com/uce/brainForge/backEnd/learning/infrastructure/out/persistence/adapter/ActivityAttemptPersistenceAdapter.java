package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.common.shared.DeliveryStatus;
import com.uce.brainForge.backEnd.learning.domain.model.ActivityAttempt;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityAttemptRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.mapper.LearningPersistenceMapper;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.ActivityAttemptJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class ActivityAttemptPersistenceAdapter implements ActivityAttemptRepository {

    private final ActivityAttemptJpaRepository jpaRepository;

    public ActivityAttemptPersistenceAdapter(ActivityAttemptJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public ActivityAttempt save(ActivityAttempt attempt) {
        return LearningPersistenceMapper.toDomain(jpaRepository.save(LearningPersistenceMapper.toEntity(attempt)));
    }

    @Override
    public Optional<ActivityAttempt> findById(UUID id) {
        return jpaRepository.findById(id).map(LearningPersistenceMapper::toDomain);
    }

    @Override
    public Optional<ActivityAttempt> findPendingByActivityIdAndStudentId(UUID activityId, UUID studentId) {
        return jpaRepository.findByActivityIdAndStudentIdAndEstadoEntrega(
                activityId, studentId, DeliveryStatus.PENDING.toDbValue())
                .map(LearningPersistenceMapper::toDomain);
    }

    @Override
    public long countByActivityIdAndStudentId(UUID activityId, UUID studentId) {
        return jpaRepository.countByActivityIdAndStudentId(activityId, studentId);
    }

    @Override
    public int findMaxAttemptNumber(UUID activityId, UUID studentId) {
        return jpaRepository.findMaxAttemptNumber(activityId, studentId);
    }
}
