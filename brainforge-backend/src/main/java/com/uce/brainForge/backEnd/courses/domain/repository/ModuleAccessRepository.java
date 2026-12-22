package com.uce.brainForge.backEnd.courses.domain.repository;

import com.uce.brainForge.backEnd.courses.domain.model.ModuleAccess;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ModuleAccessRepository {
    ModuleAccess save(ModuleAccess access);

    List<ModuleAccess> saveAll(List<ModuleAccess> accesses);

    Optional<ModuleAccess> findByModuleIdAndStudentId(UUID moduleId, UUID studentId);

    List<ModuleAccess> findByModuleIdAndStudentIdIn(UUID moduleId, List<UUID> studentIds);
}
