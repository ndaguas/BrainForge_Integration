package com.uce.brainForge.backEnd.courses.domain.repository;

import com.uce.brainForge.backEnd.courses.domain.model.CourseStudent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CourseStudentRepository {
    CourseStudent save(CourseStudent enrollment);

    Optional<CourseStudent> findByCourseIdAndStudentId(UUID courseId, UUID studentId);

    List<UUID> findStudentIdsByCourseId(UUID courseId);

    boolean existsByCourseIdAndStudentId(UUID courseId, UUID studentId);

    void deleteByCourseIdAndStudentId(UUID courseId, UUID studentId);
}
