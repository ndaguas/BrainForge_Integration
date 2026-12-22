package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity.PracticeAccessEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PracticeAccessJpaRepository extends JpaRepository<PracticeAccessEntity, UUID> {
    Optional<PracticeAccessEntity> findByPracticeIdAndStudentId(UUID practiceId, UUID studentId);

    List<PracticeAccessEntity> findByPracticeIdOrderByUpdatedAtDesc(UUID practiceId);

    @Query(value = "SELECT brainforge.is_practice_enabled(:practiceId, :studentId)", nativeQuery = true)
    boolean isPracticeEnabled(@Param("practiceId") UUID practiceId, @Param("studentId") UUID studentId);
}
