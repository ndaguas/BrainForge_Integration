package com.uce.brainForge.backEnd.courses.infrastructure.out.adapter;

import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import com.uce.brainForge.backEnd.courses.application.command.port.out.CourseExternalReferencePort;
import com.uce.brainForge.backEnd.identity.application.query.port.in.GetUserByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckAcademicPeriodExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckDepartmentExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckInstitutionExistsUseCase;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class CourseExternalReferenceAdapter implements CourseExternalReferencePort {

    private final CheckAcademicPeriodExistsUseCase checkAcademicPeriodExistsUseCase;
    private final CheckInstitutionExistsUseCase checkInstitutionExistsUseCase;
    private final CheckDepartmentExistsUseCase checkDepartmentExistsUseCase;
    private final GetUserByIdUseCase getUserByIdUseCase;

    public CourseExternalReferenceAdapter(CheckAcademicPeriodExistsUseCase checkAcademicPeriodExistsUseCase,
                                          CheckInstitutionExistsUseCase checkInstitutionExistsUseCase,
                                          CheckDepartmentExistsUseCase checkDepartmentExistsUseCase,
                                          GetUserByIdUseCase getUserByIdUseCase) {
        this.checkAcademicPeriodExistsUseCase = checkAcademicPeriodExistsUseCase;
        this.checkInstitutionExistsUseCase = checkInstitutionExistsUseCase;
        this.checkDepartmentExistsUseCase = checkDepartmentExistsUseCase;
        this.getUserByIdUseCase = getUserByIdUseCase;
    }

    @Override
    public boolean academicPeriodExists(UUID academicPeriodId) {
        return checkAcademicPeriodExistsUseCase.execute(academicPeriodId);
    }

    @Override
    public boolean institutionExists(UUID institutionId) {
        return checkInstitutionExistsUseCase.execute(institutionId);
    }

    @Override
    public boolean departmentExists(UUID departmentId) {
        return checkDepartmentExistsUseCase.execute(departmentId);
    }

    @Override
    public Optional<UserRole> findUserRole(UUID userId) {
        try {
            return Optional.of(getUserByIdUseCase.execute(userId).role());
        } catch (ResourceNotFoundException ex) {
            return Optional.empty();
        }
    }
}
