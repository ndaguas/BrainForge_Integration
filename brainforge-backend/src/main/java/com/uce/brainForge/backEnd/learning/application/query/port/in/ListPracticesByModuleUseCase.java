package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeView;

import java.util.List;
import java.util.UUID;

public interface ListPracticesByModuleUseCase {
    List<PracticeView> execute(UUID moduleId, AuthenticatedUser requester);
}
