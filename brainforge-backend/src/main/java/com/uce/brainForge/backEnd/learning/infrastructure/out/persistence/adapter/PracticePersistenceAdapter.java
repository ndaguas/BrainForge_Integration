package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.learning.domain.model.Practice;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.mapper.LearningPersistenceMapper;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.PracticeJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PracticePersistenceAdapter implements PracticeRepository {

    private final PracticeJpaRepository jpaRepository;

    public PracticePersistenceAdapter(PracticeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Practice save(Practice practice) {
        return LearningPersistenceMapper.toDomain(jpaRepository.save(LearningPersistenceMapper.toEntity(practice)));
    }

    @Override
    public Optional<Practice> findById(UUID id) {
        return jpaRepository.findById(id).map(LearningPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Practice> findByModuleIdAndOrderIndex(UUID moduleId, int orderIndex) {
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
