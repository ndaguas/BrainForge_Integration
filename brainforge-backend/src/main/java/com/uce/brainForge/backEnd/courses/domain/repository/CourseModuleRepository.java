package com.uce.brainForge.backEnd.courses.domain.repository;

import com.uce.brainForge.backEnd.courses.domain.model.CourseModule;

import java.util.Optional;
import java.util.UUID;

public interface CourseModuleRepository {
    CourseModule save(CourseModule module);

    Optional<CourseModule> findById(UUID id);

    Optional<CourseModule> findByCourseIdAndOrderIndex(UUID courseId, int orderIndex);

    Optional<CourseModule> findByCourseIdAndModuleKey(UUID courseId, String moduleKey);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
