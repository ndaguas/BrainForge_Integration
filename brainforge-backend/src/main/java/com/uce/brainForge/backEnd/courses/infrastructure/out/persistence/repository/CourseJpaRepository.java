package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.CourseEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CourseJpaRepository extends JpaRepository<CourseEntity, UUID> {
    Optional<CourseEntity> findByCode(String code);

    @Query("""
            SELECT c FROM CourseEntity c
            WHERE (:academicPeriodId IS NULL OR c.academicPeriodId = :academicPeriodId)
              AND (:professorId IS NULL OR c.professorId = :professorId)
              AND (:institutionId IS NULL OR c.institutionId = :institutionId)
              AND (:active IS NULL OR c.isActive = :active)
              AND (:pattern IS NULL OR LOWER(c.title) LIKE :pattern
                   OR LOWER(COALESCE(c.description, '')) LIKE :pattern
                   OR LOWER(c.code) LIKE :pattern)
            ORDER BY c.createdAt DESC
            """)
    Page<CourseEntity> findFiltered(@Param("pattern") String pattern,
                                    @Param("academicPeriodId") UUID academicPeriodId,
                                    @Param("professorId") UUID professorId,
                                    @Param("institutionId") UUID institutionId,
                                    @Param("active") Boolean active,
                                    Pageable pageable);

    @Query("""
            SELECT c FROM CourseEntity c
            WHERE c.createdBy = :userId OR c.professorId = :userId
            ORDER BY c.createdAt DESC
            """)
    Page<CourseEntity> findByManagerId(@Param("userId") UUID userId, Pageable pageable);

    @Query("""
            SELECT c FROM CourseEntity c
            WHERE c.id IN (SELECT cs.id.courseId FROM CourseStudentEntity cs WHERE cs.id.studentId = :studentId)
            ORDER BY c.createdAt DESC
            """)
    Page<CourseEntity> findByStudentId(@Param("studentId") UUID studentId, Pageable pageable);

    @Query(value = """
            SELECT COUNT(DISTINCT ea.student_id)
            FROM brainforge.evaluation_attempts ea
            JOIN brainforge.evaluations e ON e.id = ea.evaluation_id
            JOIN brainforge.course_modules cm ON cm.id = e.module_id
            WHERE cm.course_id = :courseId
            """, nativeQuery = true)
    long countDistinctStudentsWithEvaluations(@Param("courseId") UUID courseId);
}
