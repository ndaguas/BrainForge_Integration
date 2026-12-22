package com.uce.brainForge.backEnd.courses.application.query.port.in;

import java.util.UUID;

public interface CheckModuleEnabledForStudentUseCase {
    boolean execute(UUID moduleId, UUID studentId);
}
