package com.uce.brainForge.backEnd.learning.application.command.port.out;

import java.util.UUID;

public interface LearningExternalReferencePort {
    boolean moduleExists(UUID moduleId);

    boolean isModuleEnabledForStudent(UUID moduleId, UUID studentId);

    boolean aiModelExists(UUID aiModelId);

    boolean userExists(UUID userId);
}
