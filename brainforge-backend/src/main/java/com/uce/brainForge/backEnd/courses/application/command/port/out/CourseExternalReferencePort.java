package com.uce.brainForge.backEnd.courses.application.command.port.out;

import com.uce.brainForge.backEnd.common.shared.UserRole;

import java.util.Optional;
import java.util.UUID;

public interface CourseExternalReferencePort {
    boolean academicPeriodExists(UUID academicPeriodId);

    boolean institutionExists(UUID institutionId);

    boolean departmentExists(UUID departmentId);

    Optional<UserRole> findUserRole(UUID userId);
}
