package com.uce.brainForge.backEnd.analytics.application.query.port.in;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentActivityItemView;

import java.util.List;
import java.util.UUID;

public interface ListStudentAllActivitiesUseCase {
    List<StudentActivityItemView> execute(UUID studentId, UUID courseId, String status);
}
