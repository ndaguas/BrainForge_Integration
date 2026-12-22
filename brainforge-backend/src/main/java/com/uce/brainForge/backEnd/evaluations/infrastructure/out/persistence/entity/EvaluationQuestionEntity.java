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
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "evaluation_questions", schema = "brainforge", uniqueConstraints = {
        @UniqueConstraint(name = "uq_eval_questions_revision_order", columnNames = {"evaluation_id", "revision", "order_index"})
})
public class EvaluationQuestionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @ColumnDefault("gen_random_uuid()")
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "evaluation_id", nullable = false)
    private UUID evaluationId;

    @ColumnDefault("1")
    @Column(name = "revision", nullable = false)
    private int revision = 1;

    @Column(name = "question_key", length = 100)
    private String questionKey;

    @Column(name = "prompt", nullable = false, length = Integer.MAX_VALUE)
    private String prompt;

    @ColumnDefault("1.00")
    @Column(name = "points", nullable = false, precision = 6, scale = 2)
    private BigDecimal points = BigDecimal.ONE;

    @ColumnDefault("0")
    @Column(name = "order_index", nullable = false)
    private int orderIndex = 0;

    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnDefault("'{}'::jsonb")
    @Column(name = "metadata", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> metadata = new LinkedHashMap<>();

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
        if (metadata == null) {
            metadata = new LinkedHashMap<>();
        }
        if (points == null) {
            points = BigDecimal.ONE;
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
