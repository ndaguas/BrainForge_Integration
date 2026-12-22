package com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.response;

import com.uce.brainForge.backEnd.organization.application.query.dto.DepartmentView;
import com.uce.brainForge.backEnd.organization.domain.model.Department;

import java.time.OffsetDateTime;
import java.util.UUID;

public record DepartmentResponse(
        UUID id,
        UUID institutionId,
        String name,
        String code,
        String responsible,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static DepartmentResponse fromDomain(Department d) {
        return new DepartmentResponse(
                d.getId(), d.getInstitutionId(), d.getName(), d.getCode(),
                d.getResponsible(), d.isActive(), d.getCreatedAt(), d.getUpdatedAt()
        );
    }

    public static DepartmentResponse fromView(DepartmentView v) {
        return new DepartmentResponse(
                v.id(), v.institutionId(), v.name(), v.code(),
                v.responsible(), v.active(), v.createdAt(), v.updatedAt()
        );
    }
}
