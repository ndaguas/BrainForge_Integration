package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.learning.domain.model.UserProgress;
import com.uce.brainForge.backEnd.learning.domain.repository.UserProgressRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.mapper.LearningPersistenceMapper;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.UserProgressJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class UserProgressPersistenceAdapter implements UserProgressRepository {

    private final UserProgressJpaRepository jpaRepository;

    public UserProgressPersistenceAdapter(UserProgressJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public UserProgress save(UserProgress progress) {
        return LearningPersistenceMapper.toDomain(jpaRepository.save(LearningPersistenceMapper.toEntity(progress)));
    }

    @Override
    public Optional<UserProgress> findByStudentIdAndActivityId(UUID studentId, UUID activityId) {
        return jpaRepository.findByStudentIdAndActivityId(studentId, activityId)
                .map(LearningPersistenceMapper::toDomain);
    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }
}
