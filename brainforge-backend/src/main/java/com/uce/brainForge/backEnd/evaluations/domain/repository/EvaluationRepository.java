package com.uce.brainForge.backEnd.evaluations.domain.repository;

import com.uce.brainForge.backEnd.evaluations.domain.model.Evaluation;

import java.util.Optional;
import java.util.UUID;

public interface EvaluationRepository {
    Evaluation save(Evaluation evaluation);

    Optional<Evaluation> findById(UUID id);

    Optional<Evaluation> findByCode(String code);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
