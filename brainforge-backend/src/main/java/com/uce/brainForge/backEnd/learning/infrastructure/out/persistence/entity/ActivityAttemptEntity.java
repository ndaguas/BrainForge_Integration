package com.uce.brainForge.backEnd.learning.infrastructure.out.persistence.entity;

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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "activities_attempts", schema = "brainforge", uniqueConstraints = {
        @UniqueConstraint(name = "uq_web_activity_attempt", columnNames = {"activity_id", "student_id", "attempt_number"})
})
public class ActivityAttemptEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @ColumnDefault("gen_random_uuid()")
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "activity_id", nullable = false)
    private UUID activityId;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @ColumnDefault("1")
    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber = 1;

    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnDefault("'{}'::jsonb")
    @Column(name = "progress_data", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> progressData = new LinkedHashMap<>();

    @Column(name = "estado_entrega", nullable = false, length = 50)
    private String estadoEntrega = "pending";

    @ColumnDefault("1")
    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts = 1;

    @Column(name = "score", precision = 5, scale = 2)
    private BigDecimal score;

    @ColumnDefault("0")
    @Column(name = "correct_count", nullable = false)
    private int correctCount = 0;

    @ColumnDefault("0")
    @Column(name = "total_count", nullable = false)
    private int totalCount = 0;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "started_at", nullable = false, updatable = false)
    private OffsetDateTime startedAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (startedAt == null) {
            startedAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (progressData == null) {
            progressData = new LinkedHashMap<>();
        }
        if (estadoEntrega == null || estadoEntrega.isBlank()) {
            estadoEntrega = "pending";
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
