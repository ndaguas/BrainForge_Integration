package com.uce.brainForge.backEnd.learning.application.query.port.out;

import java.util.UUID;

public interface LearningAccessCheckReadPort {
    boolean isModuleEnabledForStudent(UUID moduleId, UUID studentId);
}
