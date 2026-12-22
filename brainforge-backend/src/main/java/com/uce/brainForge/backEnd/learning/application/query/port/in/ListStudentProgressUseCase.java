package com.uce.brainForge.backEnd.learning.application.query.port.in;

import com.uce.brainForge.backEnd.learning.application.query.dto.UserProgressView;

import java.util.List;
import java.util.UUID;

public interface ListStudentProgressUseCase {
    List<UserProgressView> execute(UUID studentId, UUID activityId);
}
