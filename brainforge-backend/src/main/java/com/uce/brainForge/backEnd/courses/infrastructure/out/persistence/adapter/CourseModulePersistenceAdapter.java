package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.mapper.CoursesPersistenceMapper;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.CourseModuleJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class CourseModulePersistenceAdapter implements CourseModuleRepository {

    private final CourseModuleJpaRepository jpaRepository;

    public CourseModulePersistenceAdapter(CourseModuleJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public CourseModule save(CourseModule module) {
        return CoursesPersistenceMapper.toDomain(jpaRepository.save(CoursesPersistenceMapper.toEntity(module)));
    }

    @Override
    public Optional<CourseModule> findById(UUID id) {
        return jpaRepository.findById(id).map(CoursesPersistenceMapper::toDomain);
    }

    @Override
    public Optional<CourseModule> findByCourseIdAndOrderIndex(UUID courseId, int orderIndex) {
        return jpaRepository.findByCourseIdAndOrderIndex(courseId, orderIndex).map(CoursesPersistenceMapper::toDomain);
    }

    @Override
    public Optional<CourseModule> findByCourseIdAndModuleKey(UUID courseId, String moduleKey) {
        return jpaRepository.findByCourseIdAndModuleKey(courseId, moduleKey).map(CoursesPersistenceMapper::toDomain);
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
