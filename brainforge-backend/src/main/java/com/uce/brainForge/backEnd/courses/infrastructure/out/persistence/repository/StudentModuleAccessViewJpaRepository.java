package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.StudentModuleAccessViewEntity;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.UUID;

public interface StudentModuleAccessViewJpaRepository extends Repository<StudentModuleAccessViewEntity, UUID> {
    List<StudentModuleAccessViewEntity> findByStudentId(UUID studentId);

    List<StudentModuleAccessViewEntity> findByStudentIdAndCourseId(UUID studentId, UUID courseId);
}
