package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.StudentPracticeAccessViewEntity;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.UUID;

public interface StudentPracticeAccessViewJpaRepository extends Repository<StudentPracticeAccessViewEntity, UUID> {
    List<StudentPracticeAccessViewEntity> findByStudentId(UUID studentId);

    List<StudentPracticeAccessViewEntity> findByStudentIdAndModuleId(UUID studentId, UUID moduleId);
}
