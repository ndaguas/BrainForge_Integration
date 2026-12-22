package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.UserProgressEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserProgressJpaRepository extends JpaRepository<UserProgressEntity, UUID> {
    Optional<UserProgressEntity> findByStudentIdAndActivityId(UUID studentId, UUID activityId);

    List<UserProgressEntity> findByStudentIdOrderByUpdatedAtDesc(UUID studentId);

    List<UserProgressEntity> findByActivityIdOrderByUpdatedAtDesc(UUID activityId);
}
