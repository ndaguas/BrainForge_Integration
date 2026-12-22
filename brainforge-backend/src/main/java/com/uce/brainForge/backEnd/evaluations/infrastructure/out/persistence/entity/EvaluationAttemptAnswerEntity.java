package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "evaluation_attempt_answers", schema = "brainforge")
public class EvaluationAttemptAnswerEntity {

    @EmbeddedId
    private EvaluationAttemptAnswerId id;

    @Column(name = "selected_option_id")
    private UUID selectedOptionId;

    @ColumnDefault("false")
    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect = false;

    @ColumnDefault("0.00")
    @Column(name = "points_earned", nullable = false, precision = 6, scale = 2)
    private BigDecimal pointsEarned = BigDecimal.ZERO;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "answered_at", nullable = false)
    private OffsetDateTime answeredAt;

    @PrePersist
    void onCreate() {
        if (answeredAt == null) {
            answeredAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
        if (pointsEarned == null) {
            pointsEarned = BigDecimal.ZERO;
        }
    }
}
