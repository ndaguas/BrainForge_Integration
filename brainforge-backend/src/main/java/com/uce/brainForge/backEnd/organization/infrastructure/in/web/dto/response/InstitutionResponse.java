package com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.organization.application.query.dto.InstitutionView;
import com.uce.brainForge.backEnd.organization.domain.model.Institution;

import java.time.OffsetDateTime;
import java.util.UUID;

public record InstitutionResponse(
        UUID id,
        String name,
        String code,
        String campus,
        String country,
        String city,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static InstitutionResponse fromDomain(Institution d) {
        return new InstitutionResponse(
                d.getId(), d.getName(), d.getCode(), d.getCampus(),
                d.getCountry(), d.getCity(), d.isActive(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static InstitutionResponse fromView(InstitutionView v) {
        return new InstitutionResponse(
                v.id(), v.name(), v.code(), v.campus(),
                v.country(), v.city(), v.active(), v.createdAt(), v.updatedAt()
        );
    }
}
