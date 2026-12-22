package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseStudentEntity;
import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseStudentId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CourseStudentJpaRepository extends JpaRepository<CourseStudentEntity, CourseStudentId> {
    @Query("SELECT cs.id.studentId FROM CourseStudentEntity cs WHERE cs.id.courseId = :courseId")
    List<UUID> findStudentIdsByCourseId(@Param("courseId") UUID courseId);

    @Query("SELECT cs FROM CourseStudentEntity cs WHERE cs.id.courseId = :courseId ORDER BY cs.enrolledAt ASC")
    Page<CourseStudentEntity> findByCourseId(@Param("courseId") UUID courseId, Pageable pageable);

    @Query("SELECT COUNT(cs) FROM CourseStudentEntity cs WHERE cs.id.courseId = :courseId")
    long countByCourseId(@Param("courseId") UUID courseId);

    @Query("SELECT COUNT(cs) FROM CourseStudentEntity cs WHERE cs.id.courseId = :courseId AND cs.accessEnabled = TRUE")
    long countActiveByCourseId(@Param("courseId") UUID courseId);

    @Query("""
            SELECT CASE WHEN COUNT(cs) > 0 THEN TRUE ELSE FALSE END
            FROM CourseStudentEntity cs, CourseEntity c
            WHERE cs.id.courseId = :courseId
              AND cs.id.studentId = :studentId
              AND cs.accessEnabled = TRUE
              AND c.id = cs.id.courseId
              AND c.isActive = TRUE
            """)
    boolean hasActiveStudentAccess(@Param("courseId") UUID courseId, @Param("studentId") UUID studentId);
}
