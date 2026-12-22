package com.uce.brainForge.backEnd.courses.domain.repository;

import com.uce.brainForge.backEnd.courses.domain.model.Course;

import java.util.Optional;
import java.util.UUID;

public interface CourseRepository {
    Course save(Course course);

    Optional<Course> findById(UUID id);

    Optional<Course> findByCode(String code);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
