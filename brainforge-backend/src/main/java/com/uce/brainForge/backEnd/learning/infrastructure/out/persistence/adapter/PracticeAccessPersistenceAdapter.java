package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.learning.domain.model.PracticeAccess;
import com.uce.brainForge.backEnd.learning.domain.repository.PracticeAccessRepository;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.mapper.LearningPersistenceMapper;
import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository.PracticeAccessJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class PracticeAccessPersistenceAdapter implements PracticeAccessRepository {

    private final PracticeAccessJpaRepository jpaRepository;

    public PracticeAccessPersistenceAdapter(PracticeAccessJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public PracticeAccess save(PracticeAccess access) {
        return LearningPersistenceMapper.toDomain(jpaRepository.save(LearningPersistenceMapper.toEntity(access)));
    }

    @Override
    public Optional<PracticeAccess> findById(UUID id) {
        return jpaRepository.findById(id).map(LearningPersistenceMapper::toDomain);
    }

    @Override
    public Optional<PracticeAccess> findByPracticeIdAndStudentId(UUID practiceId, UUID studentId) {
        return jpaRepository.findByPracticeIdAndStudentId(practiceId, studentId)
                .map(LearningPersistenceMapper::toDomain);
    }
}
