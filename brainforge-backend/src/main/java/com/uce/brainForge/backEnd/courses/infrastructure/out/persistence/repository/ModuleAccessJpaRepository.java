package com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.repository;

import com.uce.brainForge.backEnd.courses.infrastructure.out.persistence.entity.ModuleAccessEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ModuleAccessJpaRepository extends JpaRepository<ModuleAccessEntity, UUID> {
    Optional<ModuleAccessEntity> findByModuleIdAndStudentId(UUID moduleId, UUID studentId);

    List<ModuleAccessEntity> findAllByModuleIdAndStudentIdIn(UUID moduleId, Collection<UUID> studentIds);

    @Query(value = "SELECT brainforge.is_module_enabled(:moduleId, :studentId)", nativeQuery = true)
    boolean isModuleEnabled(@Param("moduleId") UUID moduleId, @Param("studentId") UUID studentId);
}
