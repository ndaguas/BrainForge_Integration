package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.courses.domain.model.Course;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.mapper.CoursesPersistenceMapper;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.CourseJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class CoursePersistenceAdapter implements CourseRepository {

    private final CourseJpaRepository jpaRepository;

    public CoursePersistenceAdapter(CourseJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Course save(Course course) {
        return CoursesPersistenceMapper.toDomain(jpaRepository.save(CoursesPersistenceMapper.toEntity(course)));
    }

    @Override
    public Optional<Course> findById(UUID id) {
        return jpaRepository.findById(id).map(CoursesPersistenceMapper::toDomain);
    }

    @Override
    public Optional<Course> findByCode(String code) {
        return jpaRepository.findByCode(code).map(CoursesPersistenceMapper::toDomain);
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
