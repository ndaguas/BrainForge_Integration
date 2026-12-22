package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "course_students", schema = "brainforge", uniqueConstraints = {
        @UniqueConstraint(name = "uq_course_students_enrollment_number", columnNames = {"enrollment_number"})
})
public class CourseStudentEntity {

    @EmbeddedId
    private CourseStudentId id;

    @Column(name = "enrollment_number", nullable = false, length = 80)
    private String enrollmentNumber;

    @ColumnDefault("true")
    @Column(name = "access_enabled", nullable = false)
    private boolean accessEnabled = true;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "enrolled_at", nullable = false, updatable = false)
    private OffsetDateTime enrolledAt;

    @PrePersist
    void onCreate() {
        if (enrolledAt == null) {
            enrolledAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
        if (enrollmentNumber == null || enrollmentNumber.isBlank()) {
            enrollmentNumber = "BF-" + UUID.randomUUID();
        }
    }
}
