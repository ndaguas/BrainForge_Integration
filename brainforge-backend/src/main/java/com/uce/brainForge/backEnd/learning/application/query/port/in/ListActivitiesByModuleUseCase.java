package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;

import java.util.List;
import java.util.UUID;

public interface ListActivitiesByModuleUseCase {
    List<ActivityView> execute(UUID moduleId);
}
