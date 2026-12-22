package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.adapter;

import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseStudentId;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.mapper.CoursesPersistenceMapper;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository.CourseStudentJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CourseStudentPersistenceAdapter implements CourseStudentRepository {

    private final CourseStudentJpaRepository jpaRepository;

    public CourseStudentPersistenceAdapter(CourseStudentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public CourseStudent save(CourseStudent enrollment) {
        return CoursesPersistenceMapper.toDomain(jpaRepository.save(CoursesPersistenceMapper.toEntity(enrollment)));
    }

    @Override
    public Optional<CourseStudent> findByCourseIdAndStudentId(UUID courseId, UUID studentId) {
        return jpaRepository.findById(new CourseStudentId(courseId, studentId))
                .map(CoursesPersistenceMapper::toDomain);
    }

    @Override
    public List<UUID> findStudentIdsByCourseId(UUID courseId) {
        return jpaRepository.findStudentIdsByCourseId(courseId);
    }

    @Override
    public boolean existsByCourseIdAndStudentId(UUID courseId, UUID studentId) {
        return jpaRepository.existsById(new CourseStudentId(courseId, studentId));
    }

    @Override
    public void deleteByCourseIdAndStudentId(UUID courseId, UUID studentId) {
        jpaRepository.deleteById(new CourseStudentId(courseId, studentId));
    }
}
