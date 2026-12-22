package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import org.hibernate.annotations.Immutable;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@Immutable
@Entity
@Table(name = "student_practice_access", schema = "brainforge")
public class StudentPracticeAccessViewEntity {

    @Id
    @Column(name = "id")
    private UUID id;

    @Column(name = "practice_id")
    private UUID practiceId;

    @Column(name = "module_id")
    private UUID moduleId;

    @Column(name = "course_id")
    private UUID courseId;

    @Column(name = "academic_period_id")
    private UUID academicPeriodId;

    @Column(name = "period_visible")
    private boolean periodVisible;

    @Column(name = "student_id")
    private UUID studentId;

    @Column(name = "practice_title")
    private String practiceTitle;

    @Column(name = "enabled")
    private boolean enabled;

    @Column(name = "currently_enabled")
    private boolean currentlyEnabled;

    @Column(name = "enabled_at")
    private OffsetDateTime enabledAt;

    @Column(name = "disabled_at")
    private OffsetDateTime disabledAt;

    @Column(name = "expires_at")
    private OffsetDateTime expiresAt;
}
