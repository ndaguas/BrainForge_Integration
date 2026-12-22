package com.uce.brainForge.backEnd.evaluations.application.query.port.out;

import java.util.UUID;

public interface EvaluationAccessCheckReadPort {
    boolean isModuleEnabledForStudent(UUID moduleId, UUID studentId);
}
