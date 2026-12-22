package com.uce.brainForge.backEnd.identity.infrastructure.out.adapter;

import com.uce.brainForge.backEnd.identity.application.command.port.out.OrganizationReferencePort;
import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckDepartmentExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckInstitutionExistsUseCase;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class OrganizationReferenceAdapter implements OrganizationReferencePort {

    private final CheckInstitutionExistsUseCase checkInstitutionExistsUseCase;
    private final CheckDepartmentExistsUseCase checkDepartmentExistsUseCase;

    public OrganizationReferenceAdapter(CheckInstitutionExistsUseCase checkInstitutionExistsUseCase,
                                        CheckDepartmentExistsUseCase checkDepartmentExistsUseCase) {
        this.checkInstitutionExistsUseCase = checkInstitutionExistsUseCase;
        this.checkDepartmentExistsUseCase = checkDepartmentExistsUseCase;
    }

    @Override
    public boolean institutionExists(UUID institutionId) {
        return checkInstitutionExistsUseCase.execute(institutionId);
    }

    @Override
    public boolean departmentExists(UUID departmentId) {
        return checkDepartmentExistsUseCase.execute(departmentId);
    }
}
