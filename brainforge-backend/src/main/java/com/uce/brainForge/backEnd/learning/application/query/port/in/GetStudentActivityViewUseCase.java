package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;

import java.util.UUID;

public interface GetStudentActivityViewUseCase {
    ActivityView execute(UUID id, UUID studentId);
}
