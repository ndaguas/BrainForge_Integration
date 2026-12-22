package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.learning.domain.model.Activity;
import com.uce.brainForge.backEnd.learning.domain.repository.ActivityRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.mapper.LearningPersistenceMapper;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.ActivityJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class ActivityPersistenceAdapter implements ActivityRepository {

    private final ActivityJpaRepository jpaRepository;

    public ActivityPersistenceAdapter(ActivityJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Activity save(Activity activity) {
        return LearningPersistenceMapper.toDomain(jpaRepository.save(LearningPersistenceMapper.toEntity(activity)));
    }

    @Override
    public Optional<Activity> findById(UUID id) {
        return jpaRepository.findById(id).map(LearningPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Activity> findByModuleIdAndOrderIndex(UUID moduleId, int orderIndex) {
        return jpaRepository.findByModuleIdAndOrderIndex(moduleId, orderIndex).map(LearningPersistenceMapper::toDomain);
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
