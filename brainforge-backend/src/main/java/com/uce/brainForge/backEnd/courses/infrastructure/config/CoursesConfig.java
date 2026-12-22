package com.uce.brainForge.backEnd.courses.infrastructure.config;

import com.uce.brainForge.backEnd.courses.application.command.port.in.CreateCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.CreateCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.DeleteCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.DeleteCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.EnrollStudentByCodeUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.EnrollStudentInCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.GrantModuleAccessToCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.RemoveStudentFromCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.RevokeModuleAccessFromCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.SetCourseStudentAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.SetStudentModuleAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.UpdateCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.UpdateCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.out.CourseExternalReferencePort;
import com.uce.brainForge.backEnd.courses.application.command.usecase.CreateCourseModuleUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.CreateCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.DeleteCourseModuleUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.DeleteCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.EnrollStudentByCodeUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.EnrollStudentInCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.GrantModuleAccessToCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.RemoveStudentFromCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.RevokeModuleAccessFromCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.SetCourseStudentAccessUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.SetStudentModuleAccessUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.UpdateCourseModuleUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.command.usecase.UpdateCourseUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckCourseModuleExistsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckModuleEnabledForStudentUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckStudentCourseAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseByCodeUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseByIdUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseModuleByIdUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseStatisticsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListAllCourseModulesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCourseModulesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCourseStudentsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCoursesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListModuleStudentStatusesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListMyCoursesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListStudentModuleAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseModuleReadPort;
import com.uce.brainForge.backEnd.courses.application.query.port.out.CourseReadPort;
import com.uce.brainForge.backEnd.courses.application.query.port.out.ModuleAccessReadPort;
import com.uce.brainForge.backEnd.courses.application.query.usecase.CheckCourseModuleExistsUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.CheckModuleEnabledForStudentUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.CheckStudentCourseAccessUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.GetCourseByCodeUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.GetCourseByIdUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.GetCourseModuleByIdUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.GetCourseStatisticsUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.ListAllCourseModulesUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.ListCourseModulesUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.ListCourseStudentsUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.ListCoursesUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.ListModuleStudentStatusesUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.ListMyCoursesUseCaseImpl;
import com.uce.brainForge.backEnd.courses.application.query.usecase.ListStudentModuleAccessUseCaseImpl;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseModuleRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.CourseStudentRepository;
import com.uce.brainForge.backEnd.courses.domain.repository.ModuleAccessRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CoursesConfig {

    // ---- Course & Enrollment Commands ----

    @Bean
    public CreateCourseUseCase createCourseUseCase(CourseRepository courseRepository,
                                                   CourseExternalReferencePort externalReferencePort) {
        return new CreateCourseUseCaseImpl(courseRepository, externalReferencePort);
    }

    @Bean
    public UpdateCourseUseCase updateCourseUseCase(CourseRepository courseRepository,
                                                   CourseExternalReferencePort externalReferencePort) {
        return new UpdateCourseUseCaseImpl(courseRepository, externalReferencePort);
    }

    @Bean
    public DeleteCourseUseCase deleteCourseUseCase(CourseRepository courseRepository) {
        return new DeleteCourseUseCaseImpl(courseRepository);
    }

    @Bean
    public EnrollStudentInCourseUseCase enrollStudentInCourseUseCase(CourseRepository courseRepository,
                                                                     CourseStudentRepository courseStudentRepository,
                                                                     CourseExternalReferencePort externalReferencePort) {
        return new EnrollStudentInCourseUseCaseImpl(courseRepository, courseStudentRepository, externalReferencePort);
    }

    @Bean
    public EnrollStudentByCodeUseCase enrollStudentByCodeUseCase(CourseRepository courseRepository,
                                                                 CourseStudentRepository courseStudentRepository,
                                                                 CourseExternalReferencePort externalReferencePort) {
        return new EnrollStudentByCodeUseCaseImpl(courseRepository, courseStudentRepository, externalReferencePort);
    }

    @Bean
    public SetCourseStudentAccessUseCase setCourseStudentAccessUseCase(CourseRepository courseRepository,
                                                                       CourseStudentRepository courseStudentRepository) {
        return new SetCourseStudentAccessUseCaseImpl(courseRepository, courseStudentRepository);
    }

    @Bean
    public RemoveStudentFromCourseUseCase removeStudentFromCourseUseCase(CourseRepository courseRepository,
                                                                         CourseStudentRepository courseStudentRepository) {
        return new RemoveStudentFromCourseUseCaseImpl(courseRepository, courseStudentRepository);
    }

    // ---- Course Module Commands ----

    @Bean
    public CreateCourseModuleUseCase createCourseModuleUseCase(CourseModuleRepository courseModuleRepository,
                                                               CourseRepository courseRepository) {
        return new CreateCourseModuleUseCaseImpl(courseModuleRepository, courseRepository);
    }

    @Bean
    public UpdateCourseModuleUseCase updateCourseModuleUseCase(CourseModuleRepository courseModuleRepository,
                                                               CourseRepository courseRepository) {
        return new UpdateCourseModuleUseCaseImpl(courseModuleRepository, courseRepository);
    }

    @Bean
    public DeleteCourseModuleUseCase deleteCourseModuleUseCase(CourseModuleRepository courseModuleRepository,
                                                               CourseRepository courseRepository) {
        return new DeleteCourseModuleUseCaseImpl(courseModuleRepository, courseRepository);
    }

    // ---- Module Access Commands ----

    @Bean
    public SetStudentModuleAccessUseCase setStudentModuleAccessUseCase(ModuleAccessRepository moduleAccessRepository,
                                                                       CourseModuleRepository courseModuleRepository,
                                                                       CourseRepository courseRepository,
                                                                       CourseStudentRepository courseStudentRepository) {
        return new SetStudentModuleAccessUseCaseImpl(
                moduleAccessRepository, courseModuleRepository, courseRepository, courseStudentRepository);
    }

    @Bean
    public GrantModuleAccessToCourseUseCase grantModuleAccessToCourseUseCase(ModuleAccessRepository moduleAccessRepository,
                                                                             CourseModuleRepository courseModuleRepository,
                                                                             CourseRepository courseRepository,
                                                                             CourseStudentRepository courseStudentRepository) {
        return new GrantModuleAccessToCourseUseCaseImpl(
                moduleAccessRepository, courseModuleRepository, courseRepository, courseStudentRepository);
    }

    @Bean
    public RevokeModuleAccessFromCourseUseCase revokeModuleAccessFromCourseUseCase(ModuleAccessRepository moduleAccessRepository,
                                                                                   CourseModuleRepository courseModuleRepository,
                                                                                   CourseRepository courseRepository,
                                                                                   CourseStudentRepository courseStudentRepository) {
        return new RevokeModuleAccessFromCourseUseCaseImpl(
                moduleAccessRepository, courseModuleRepository, courseRepository, courseStudentRepository);
    }

    // ---- Queries ----

    @Bean
    public GetCourseByIdUseCase getCourseByIdUseCase(CourseReadPort courseReadPort) {
        return new GetCourseByIdUseCaseImpl(courseReadPort);
    }

    @Bean
    public GetCourseByCodeUseCase getCourseByCodeUseCase(CourseReadPort courseReadPort) {
        return new GetCourseByCodeUseCaseImpl(courseReadPort);
    }

    @Bean
    public ListCoursesUseCase listCoursesUseCase(CourseReadPort courseReadPort) {
        return new ListCoursesUseCaseImpl(courseReadPort);
    }

    @Bean
    public ListMyCoursesUseCase listMyCoursesUseCase(CourseReadPort courseReadPort) {
        return new ListMyCoursesUseCaseImpl(courseReadPort);
    }

    @Bean
    public ListCourseStudentsUseCase listCourseStudentsUseCase(CourseReadPort courseReadPort) {
        return new ListCourseStudentsUseCaseImpl(courseReadPort);
    }

    @Bean
    public CheckStudentCourseAccessUseCase checkStudentCourseAccessUseCase(CourseReadPort courseReadPort) {
        return new CheckStudentCourseAccessUseCaseImpl(courseReadPort);
    }

    @Bean
    public GetCourseStatisticsUseCase getCourseStatisticsUseCase(CourseReadPort courseReadPort) {
        return new GetCourseStatisticsUseCaseImpl(courseReadPort);
    }

    @Bean
    public GetCourseModuleByIdUseCase getCourseModuleByIdUseCase(CourseModuleReadPort courseModuleReadPort) {
        return new GetCourseModuleByIdUseCaseImpl(courseModuleReadPort);
    }

    @Bean
    public CheckCourseModuleExistsUseCase checkCourseModuleExistsUseCase(CourseModuleReadPort courseModuleReadPort) {
        return new CheckCourseModuleExistsUseCaseImpl(courseModuleReadPort);
    }

    @Bean
    public ListAllCourseModulesUseCase listAllCourseModulesUseCase(CourseModuleReadPort courseModuleReadPort) {
        return new ListAllCourseModulesUseCaseImpl(courseModuleReadPort);
    }

    @Bean
    public ListCourseModulesUseCase listCourseModulesUseCase(CourseReadPort courseReadPort,
                                                             CourseModuleReadPort courseModuleReadPort) {
        return new ListCourseModulesUseCaseImpl(courseReadPort, courseModuleReadPort);
    }

    @Bean
    public CheckModuleEnabledForStudentUseCase checkModuleEnabledForStudentUseCase(ModuleAccessReadPort moduleAccessReadPort) {
        return new CheckModuleEnabledForStudentUseCaseImpl(moduleAccessReadPort);
    }

    @Bean
    public ListStudentModuleAccessUseCase listStudentModuleAccessUseCase(ModuleAccessReadPort moduleAccessReadPort) {
        return new ListStudentModuleAccessUseCaseImpl(moduleAccessReadPort);
    }

    @Bean
    public ListModuleStudentStatusesUseCase listModuleStudentStatusesUseCase(CourseReadPort courseReadPort,
                                                                             CourseModuleReadPort courseModuleReadPort,
                                                                             ModuleAccessReadPort moduleAccessReadPort) {
        return new ListModuleStudentStatusesUseCaseImpl(courseReadPort, courseModuleReadPort, moduleAccessReadPort);
    }
}
