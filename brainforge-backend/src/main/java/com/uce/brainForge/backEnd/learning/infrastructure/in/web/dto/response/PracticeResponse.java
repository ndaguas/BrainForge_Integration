package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.learning.application.query.dto.PracticeView;
import com.uce.brainForge.backEnd.learning.domain.model.Practice;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record PracticeResponse(
        UUID id,
        UUID moduleId,
        String title,
        String description,
        String practiceType,
        UUID aiModelId,
        String instructions,
        Map<String, Object> content,
        int orderIndex,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static PracticeResponse fromDomain(Practice d) {
        return new PracticeResponse(
                d.getId(), d.getModuleId(), d.getTitle(), d.getDescription(),
                d.getPracticeType(), d.getAiModelId(), d.getInstructions(),
                d.getContent(), d.getOrderIndex(), d.isActive(),
                d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static PracticeResponse fromView(PracticeView v) {
        return new PracticeResponse(
                v.id(), v.moduleId(), v.title(), v.description(),
                v.practiceType(), v.aiModelId(), v.instructions(),
                v.content(), v.orderIndex(), v.active(),
                v.createdAt(), v.updatedAt()
        );
    }
}
