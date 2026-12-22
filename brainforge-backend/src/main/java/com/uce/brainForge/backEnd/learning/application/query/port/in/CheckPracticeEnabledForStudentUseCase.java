package com.uce.brainForge.backEnd.learning.application.query.port.in;

import java.util.UUID;

public interface CheckPracticeEnabledForStudentUseCase {
    boolean execute(UUID practiceId, UUID studentId);
}
