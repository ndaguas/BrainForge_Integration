package com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.organization.application.query.dto.AcademicPeriodView;
import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AcademicPeriodResponse(
        UUID id,
        UUID institutionId,
        String code,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        boolean visible,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static AcademicPeriodResponse fromDomain(AcademicPeriod d) {
        return new AcademicPeriodResponse(
                d.getId(), d.getInstitutionId(), d.getCode(), d.getName(),
                d.getStartDate(), d.getEndDate(), d.isVisible(), d.isActive(),
                d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static AcademicPeriodResponse fromView(AcademicPeriodView v) {
        return new AcademicPeriodResponse(
                v.id(), v.institutionId(), v.code(), v.name(),
                v.startDate(), v.endDate(), v.visible(), v.active(),
                v.createdAt(), v.updatedAt()
        );
    }
}
