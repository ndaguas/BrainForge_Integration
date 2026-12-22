package com.uce.brainForge.backEnd.organization.infrastructure.config;

import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeAcademicPeriodFlagsUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeDepartmentStatusUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeInstitutionStatusUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.application.command.usecase.ChangeAcademicPeriodFlagsUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.ChangeDepartmentStatusUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.ChangeInstitutionStatusUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.CreateAcademicPeriodUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.CreateDepartmentUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.CreateInstitutionUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.DeleteAcademicPeriodUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.DeleteDepartmentUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.DeleteInstitutionUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.UpdateAcademicPeriodUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.UpdateDepartmentUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.command.usecase.UpdateInstitutionUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckAcademicPeriodExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckDepartmentExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.CheckInstitutionExistsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetAcademicPeriodByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetDepartmentByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetInstitutionByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListAcademicPeriodsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListDepartmentsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListInstitutionsUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.out.AcademicPeriodReadPort;
import com.uce.brainForge.backEnd.organization.application.query.port.out.DepartmentReadPort;
import com.uce.brainForge.backEnd.organization.application.query.port.out.InstitutionReadPort;
import com.uce.brainForge.backEnd.organization.application.query.usecase.CheckAcademicPeriodExistsUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.usecase.CheckDepartmentExistsUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.usecase.CheckInstitutionExistsUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.usecase.GetAcademicPeriodByIdUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.usecase.GetDepartmentByIdUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.usecase.GetInstitutionByIdUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.usecase.ListAcademicPeriodsUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.usecase.ListDepartmentsUseCaseImpl;
import com.uce.brainForge.backEnd.organization.application.query.usecase.ListInstitutionsUseCaseImpl;
import com.uce.brainForge.backEnd.organization.domain.repository.AcademicPeriodRepository;
import com.uce.brainForge.backEnd.organization.domain.repository.DepartmentRepository;
import com.uce.brainForge.backEnd.organization.domain.repository.InstitutionRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OrganizationConfig {

    @Bean public CreateInstitutionUseCase createInstitutionUseCase(InstitutionRepository repo) { return new CreateInstitutionUseCaseImpl(repo); }
    @Bean public UpdateInstitutionUseCase updateInstitutionUseCase(InstitutionRepository repo) { return new UpdateInstitutionUseCaseImpl(repo); }
    @Bean public ChangeInstitutionStatusUseCase changeInstitutionStatusUseCase(InstitutionRepository repo) { return new ChangeInstitutionStatusUseCaseImpl(repo); }
    @Bean public DeleteInstitutionUseCase deleteInstitutionUseCase(InstitutionRepository repo) { return new DeleteInstitutionUseCaseImpl(repo); }

    @Bean public CreateDepartmentUseCase createDepartmentUseCase(DepartmentRepository dRepo, InstitutionRepository iRepo) { return new CreateDepartmentUseCaseImpl(dRepo, iRepo); }
    @Bean public UpdateDepartmentUseCase updateDepartmentUseCase(DepartmentRepository dRepo, InstitutionRepository iRepo) { return new UpdateDepartmentUseCaseImpl(dRepo, iRepo); }
    @Bean public ChangeDepartmentStatusUseCase changeDepartmentStatusUseCase(DepartmentRepository repo) { return new ChangeDepartmentStatusUseCaseImpl(repo); }
    @Bean public DeleteDepartmentUseCase deleteDepartmentUseCase(DepartmentRepository repo) { return new DeleteDepartmentUseCaseImpl(repo); }

    @Bean public CreateAcademicPeriodUseCase createAcademicPeriodUseCase(AcademicPeriodRepository pRepo, InstitutionRepository iRepo) { return new CreateAcademicPeriodUseCaseImpl(pRepo, iRepo); }
    @Bean public UpdateAcademicPeriodUseCase updateAcademicPeriodUseCase(AcademicPeriodRepository pRepo, InstitutionRepository iRepo) { return new UpdateAcademicPeriodUseCaseImpl(pRepo, iRepo); }
    @Bean public ChangeAcademicPeriodFlagsUseCase changeAcademicPeriodFlagsUseCase(AcademicPeriodRepository repo) { return new ChangeAcademicPeriodFlagsUseCaseImpl(repo); }
    @Bean public DeleteAcademicPeriodUseCase deleteAcademicPeriodUseCase(AcademicPeriodRepository repo) { return new DeleteAcademicPeriodUseCaseImpl(repo); }

    @Bean public GetInstitutionByIdUseCase getInstitutionByIdUseCase(InstitutionReadPort port) { return new GetInstitutionByIdUseCaseImpl(port); }
    @Bean public CheckInstitutionExistsUseCase checkInstitutionExistsUseCase(InstitutionReadPort port) { return new CheckInstitutionExistsUseCaseImpl(port); }
    @Bean public ListInstitutionsUseCase listInstitutionsUseCase(InstitutionReadPort port) { return new ListInstitutionsUseCaseImpl(port); }

    @Bean public GetDepartmentByIdUseCase getDepartmentByIdUseCase(DepartmentReadPort port) { return new GetDepartmentByIdUseCaseImpl(port); }
    @Bean public CheckDepartmentExistsUseCase checkDepartmentExistsUseCase(DepartmentReadPort port) { return new CheckDepartmentExistsUseCaseImpl(port); }
    @Bean public ListDepartmentsUseCase listDepartmentsUseCase(DepartmentReadPort port) { return new ListDepartmentsUseCaseImpl(port); }

    @Bean public GetAcademicPeriodByIdUseCase getAcademicPeriodByIdUseCase(AcademicPeriodReadPort port) { return new GetAcademicPeriodByIdUseCaseImpl(port); }
    @Bean public CheckAcademicPeriodExistsUseCase checkAcademicPeriodExistsUseCase(AcademicPeriodReadPort port) { return new CheckAcademicPeriodExistsUseCaseImpl(port); }
    @Bean public ListAcademicPeriodsUseCase listAcademicPeriodsUseCase(AcademicPeriodReadPort port) { return new ListAcademicPeriodsUseCaseImpl(port); }
}
