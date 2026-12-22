package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "evaluation_question_options", schema = "brainforge", uniqueConstraints = {
        @UniqueConstraint(name = "uq_eval_options_key", columnNames = {"question_id", "option_key"}),
        @UniqueConstraint(name = "uq_eval_options_order", columnNames = {"question_id", "order_index"})
})
public class EvaluationQuestionOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @ColumnDefault("gen_random_uuid()")
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "question_id", nullable = false)
    private UUID questionId;

    @Column(name = "option_key", nullable = false, length = 100)
    private String optionKey;

    @Column(name = "option_text", nullable = false, length = Integer.MAX_VALUE)
    private String optionText;

    @ColumnDefault("false")
    @Column(name = "is_correct", nullable = false)
    private boolean isCorrect = false;

    @ColumnDefault("0")
    @Column(name = "order_index", nullable = false)
    private int orderIndex = 0;
}
