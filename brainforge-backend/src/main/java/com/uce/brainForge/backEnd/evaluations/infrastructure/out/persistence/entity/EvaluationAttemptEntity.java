package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "evaluation_attempts", schema = "brainforge", uniqueConstraints = {
        @UniqueConstraint(name = "uq_web_evaluation_attempt", columnNames = {"evaluation_id", "student_id", "attempt_number"})
})
public class EvaluationAttemptEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @ColumnDefault("gen_random_uuid()")
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "evaluation_id", nullable = false)
    private UUID evaluationId;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @ColumnDefault("1")
    @Column(name = "attempt_number", nullable = false)
    private int attemptNumber = 1;

    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnDefault("'{}'::jsonb")
    @Column(name = "answers", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> answers = new LinkedHashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnDefault("'[]'::jsonb")
    @Column(name = "question_snapshot", nullable = false, columnDefinition = "jsonb")
    private List<Map<String, Object>> questionSnapshot = new ArrayList<>();

    @Column(name = "score", precision = 5, scale = 2)
    private BigDecimal score;

    @ColumnDefault("0")
    @Column(name = "correct_count", nullable = false)
    private int correctCount = 0;

    @ColumnDefault("0")
    @Column(name = "total_count", nullable = false)
    private int totalCount = 0;

    @Column(name = "estado_entrega", nullable = false, length = 50)
    private String estadoEntrega = "pending";

    @Column(name = "time_spent_seconds")
    private Integer timeSpentSeconds;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "started_at", nullable = false, updatable = false)
    private OffsetDateTime startedAt;

    @Column(name = "deadline_at")
    private OffsetDateTime deadlineAt;

    @Column(name = "completed_at")
    private OffsetDateTime completedAt;

    @PrePersist
    void onCreate() {
        if (startedAt == null) {
            startedAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
        if (answers == null) {
            answers = new LinkedHashMap<>();
        }
        if (questionSnapshot == null) {
            questionSnapshot = new ArrayList<>();
        }
        if (estadoEntrega == null || estadoEntrega.isBlank()) {
            estadoEntrega = "pending";
        }
    }
}
