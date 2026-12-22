package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;

import java.util.UUID;

public interface GetActivityByIdUseCase {
    ActivityView execute(UUID id);
}
