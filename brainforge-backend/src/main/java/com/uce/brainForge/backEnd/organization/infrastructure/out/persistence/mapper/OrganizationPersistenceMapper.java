package com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.mapper;

import com.uce.brainForge.backEnd.organization.domain.model.AcademicPeriod;
import com.uce.brainForge.backEnd.organization.domain.model.Department;
import com.uce.brainForge.backEnd.organization.domain.model.Institution;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.AcademicPeriodEntity;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.DepartmentEntity;
import com.uce.brainForge.backEnd.organization.infrastructure.out.persistence.entity.InstitutionEntity;

public final class OrganizationPersistenceMapper {

    private OrganizationPersistenceMapper() {
    }

    public static Institution toDomain(InstitutionEntity e) {
        return Institution.builder()
                .id(e.getId())
                .name(e.getName())
                .code(e.getCode())
                .campus(e.getCampus())
                .country(e.getCountry())
                .city(e.getCity())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static InstitutionEntity toEntity(Institution d) {
        InstitutionEntity e = new InstitutionEntity();
        e.setId(d.getId());
        e.setName(d.getName());
        e.setCode(d.getCode());
        e.setCampus(d.getCampus());
        e.setCountry(d.getCountry());
        e.setCity(d.getCity());
        e.setActive(d.isActive());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static Department toDomain(DepartmentEntity e) {
        return Department.builder()
                .id(e.getId())
                .institutionId(e.getInstitutionId())
                .name(e.getName())
                .code(e.getCode())
                .responsible(e.getResponsible())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static DepartmentEntity toEntity(Department d) {
        DepartmentEntity e = new DepartmentEntity();
        e.setId(d.getId());
        e.setInstitutionId(d.getInstitutionId());
        e.setName(d.getName());
        e.setCode(d.getCode());
        e.setResponsible(d.getResponsible());
        e.setActive(d.isActive());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }

    public static AcademicPeriod toDomain(AcademicPeriodEntity e) {
        return AcademicPeriod.builder()
                .id(e.getId())
                .institutionId(e.getInstitutionId())
                .code(e.getCode())
                .name(e.getName())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .visible(e.isVisible())
                .active(e.isActive())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }

    public static AcademicPeriodEntity toEntity(AcademicPeriod d) {
        AcademicPeriodEntity e = new AcademicPeriodEntity();
        e.setId(d.getId());
        e.setInstitutionId(d.getInstitutionId());
        e.setCode(d.getCode());
        e.setName(d.getName());
        e.setStartDate(d.getStartDate());
        e.setEndDate(d.getEndDate());
        e.setVisible(d.isVisible());
        e.setActive(d.isActive());
        e.setCreatedAt(d.getCreatedAt());
        e.setUpdatedAt(d.getUpdatedAt());
        return e;
    }
}
