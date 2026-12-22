package com.uce.brainForge.backEnd.courses.application.query.port.in;

import java.util.UUID;

public interface CheckCourseModuleExistsUseCase {
    boolean execute(UUID moduleId);
}
