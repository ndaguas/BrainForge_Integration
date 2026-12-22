package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "evaluations", schema = "brainforge", uniqueConstraints = {
        @UniqueConstraint(name = "uq_evaluations_code", columnNames = {"code"})
})
public class EvaluationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @ColumnDefault("gen_random_uuid()")
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "module_id", nullable = false)
    private UUID moduleId;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "instructions", length = Integer.MAX_VALUE)
    private String instructions;

    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnDefault("'[]'::jsonb")
    @Column(name = "questions", nullable = false, columnDefinition = "jsonb")
    private List<Map<String, Object>> questions = new ArrayList<>();

    @ColumnDefault("60.00")
    @Column(name = "passing_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal passingScore = BigDecimal.valueOf(60.00);

    @ColumnDefault("false")
    @Column(name = "lock_labels", nullable = false)
    private boolean lockLabels = false;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @ColumnDefault("true")
    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @ColumnDefault("1")
    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts = 1;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @ColumnDefault("1")
    @Column(name = "revision", nullable = false)
    private int revision = 1;

    @Column(name = "code", length = 50)
    private String code;

    @Column(name = "access_code", length = 100)
    private String accessCode;

    @ColumnDefault("false")
    @Column(name = "require_access_code", nullable = false)
    private boolean requireAccessCode = false;

    @Column(name = "pin_code", length = 50)
    private String pinCode;

    @Column(name = "closing_date")
    private OffsetDateTime closingDate;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (questions == null) {
            questions = new ArrayList<>();
        }
        if (passingScore == null) {
            passingScore = BigDecimal.valueOf(60.00);
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
