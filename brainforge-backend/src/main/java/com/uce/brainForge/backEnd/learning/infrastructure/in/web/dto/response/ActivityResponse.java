package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.learning.application.query.dto.ActivityView;
import com.uce.brainForge.backEnd.learning.domain.model.Activity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ActivityResponse(
        UUID id,
        UUID moduleId,
        String title,
        String instructions,
        List<Map<String, Object>> questions,
        int orderIndex,
        Integer durationMinutes,
        OffsetDateTime closingDate,
        int maxAttempts,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static ActivityResponse fromDomain(Activity d) {
        return new ActivityResponse(
                d.getId(), d.getModuleId(), d.getTitle(), d.getInstructions(),
                d.getQuestions(), d.getOrderIndex(), d.getDurationMinutes(),
                d.getClosingDate(), d.getMaxAttempts(), d.isActive(),
                d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static ActivityResponse fromView(ActivityView v) {
        return new ActivityResponse(
                v.id(), v.moduleId(), v.title(), v.instructions(),
                v.questions(), v.orderIndex(), v.durationMinutes(),
                v.closingDate(), v.maxAttempts(), v.active(),
                v.createdAt(), v.updatedAt()
        );
    }
}
