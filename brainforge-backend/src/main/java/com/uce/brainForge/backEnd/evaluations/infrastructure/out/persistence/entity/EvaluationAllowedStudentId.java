package com.uce.brainForge.backEnd.evaluations.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class EvaluationAllowedStudentId implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Column(name = "evaluation_id", nullable = false)
    private UUID evaluationId;

    @Column(name = "student_id", nullable = false)
    private UUID studentId;
}
