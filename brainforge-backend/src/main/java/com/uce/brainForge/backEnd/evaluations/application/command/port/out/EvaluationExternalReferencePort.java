package com.uce.brainForge.backEnd.evaluations.application.command.port.out;

import java.util.UUID;

public interface EvaluationExternalReferencePort {
    boolean moduleExists(UUID moduleId);

    boolean isModuleEnabledForStudent(UUID moduleId, UUID studentId);

    boolean userExists(UUID userId);
}
