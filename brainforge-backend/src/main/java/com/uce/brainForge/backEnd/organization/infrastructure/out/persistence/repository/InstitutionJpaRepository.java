package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.InstitutionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface InstitutionJpaRepository extends JpaRepository<InstitutionEntity, UUID> {
    Optional<InstitutionEntity> findByNameIgnoreCase(String name);

    Optional<InstitutionEntity> findByCode(String code);

    Page<InstitutionEntity> findAllByOrderByNameAsc(Pageable pageable);

    Page<InstitutionEntity> findByIsActiveTrueOrderByNameAsc(Pageable pageable);
}
