package com.uce.brainForge.backEnd.identity.application.command.port.out;

import java.util.UUID;

public interface OrganizationReferencePort {
    boolean institutionExists(UUID institutionId);

    boolean departmentExists(UUID departmentId);
}
