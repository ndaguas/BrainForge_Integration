package com.uce.brainForge.backEnd.organization.domain.repository;

import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;

import java.util.Optional;
import java.util.UUID;

public interface AcademicPeriodRepository {
    AcademicPeriod save(AcademicPeriod academicPeriod);

    Optional<AcademicPeriod> findById(UUID id);

    Optional<AcademicPeriod> findByCode(String code);

    boolean existsById(UUID id);

    void deleteById(UUID id);
}
