package com.uce.brainForge.backEnd.analytics.infrastructure.config;

import com.uce.brainForge.backEnd.analytics.application.query.port.in.ExportCourseReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateActivityNotesExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateCourseStudentsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateExamNotesExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateStudentAcademicPdfReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUniversitiesResultsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUniversityCoursesResultsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUsersExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetCourseAcademicInformationUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetGlobalAcademicSummaryUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetStudentAcademicInfoUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetUniversityAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListCoursePerformanceUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListCourseStudentsAcademicInfoUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentAllActivitiesUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentCourseAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentCoursesProgressUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListUniversitiesAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListUniversityCoursesAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.PdfReportGeneratorPort;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.ExportCourseReportUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GenerateActivityNotesExcelReportUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GenerateCourseStudentsExcelReportUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GenerateExamNotesExcelReportUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GenerateStudentAcademicPdfReportUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GenerateUniversitiesResultsExcelReportUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GenerateUniversityCoursesResultsExcelReportUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GenerateUsersExcelReportUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GetCourseAcademicInformationUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GetGlobalAcademicSummaryUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GetStudentAcademicInfoUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.GetUniversityAcademicResultsUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.ListCoursePerformanceUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.ListCourseStudentsAcademicInfoUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.ListStudentAllActivitiesUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.ListStudentCourseAcademicResultsUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.ListStudentCoursesProgressUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.ListUniversitiesAcademicResultsUseCaseImpl;
import com.uce.brainForge.backEnd.analytics.application.query.usecase.ListUniversityCoursesAcademicResultsUseCaseImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AnalyticsConfig {

    @Bean
    public GetGlobalAcademicSummaryUseCase getGlobalAcademicSummaryUseCase(AcademicAnalyticsReadPort readPort) {
        return new GetGlobalAcademicSummaryUseCaseImpl(readPort);
    }

    @Bean
    public ListUniversitiesAcademicResultsUseCase listUniversitiesAcademicResultsUseCase(AcademicAnalyticsReadPort readPort) {
        return new ListUniversitiesAcademicResultsUseCaseImpl(readPort);
    }

    @Bean
    public GetUniversityAcademicResultsUseCase getUniversityAcademicResultsUseCase(AcademicAnalyticsReadPort readPort) {
        return new GetUniversityAcademicResultsUseCaseImpl(readPort);
    }

    @Bean
    public ListUniversityCoursesAcademicResultsUseCase listUniversityCoursesAcademicResultsUseCase(AcademicAnalyticsReadPort readPort) {
        return new ListUniversityCoursesAcademicResultsUseCaseImpl(readPort);
    }

    @Bean
    public GetCourseAcademicInformationUseCase getCourseAcademicInformationUseCase(AcademicAnalyticsReadPort readPort) {
        return new GetCourseAcademicInformationUseCaseImpl(readPort);
    }

    @Bean
    public ListCourseStudentsAcademicInfoUseCase listCourseStudentsAcademicInfoUseCase(AcademicAnalyticsReadPort readPort) {
        return new ListCourseStudentsAcademicInfoUseCaseImpl(readPort);
    }

    @Bean
    public GetStudentAcademicInfoUseCase getStudentAcademicInfoUseCase(AcademicAnalyticsReadPort readPort) {
        return new GetStudentAcademicInfoUseCaseImpl(readPort);
    }

    @Bean
    public ListCoursePerformanceUseCase listCoursePerformanceUseCase(AcademicAnalyticsReadPort readPort) {
        return new ListCoursePerformanceUseCaseImpl(readPort);
    }

    @Bean
    public ListStudentCoursesProgressUseCase listStudentCoursesProgressUseCase(AcademicAnalyticsReadPort readPort) {
        return new ListStudentCoursesProgressUseCaseImpl(readPort);
    }

    @Bean
    public ListStudentAllActivitiesUseCase listStudentAllActivitiesUseCase(AcademicAnalyticsReadPort readPort) {
        return new ListStudentAllActivitiesUseCaseImpl(readPort);
    }

    @Bean
    public ListStudentCourseAcademicResultsUseCase listStudentCourseAcademicResultsUseCase(AcademicAnalyticsReadPort readPort) {
        return new ListStudentCourseAcademicResultsUseCaseImpl(readPort);
    }

    @Bean
    public GenerateUsersExcelReportUseCase generateUsersExcelReportUseCase(AcademicAnalyticsReadPort readPort,
                                                                           ExcelReportGeneratorPort excelGenerator) {
        return new GenerateUsersExcelReportUseCaseImpl(readPort, excelGenerator);
    }

    @Bean
    public GenerateCourseStudentsExcelReportUseCase generateCourseStudentsExcelReportUseCase(
            AcademicAnalyticsReadPort readPort,
            ExcelReportGeneratorPort excelGenerator) {
        return new GenerateCourseStudentsExcelReportUseCaseImpl(readPort, excelGenerator);
    }

    @Bean
    public GenerateActivityNotesExcelReportUseCase generateActivityNotesExcelReportUseCase(
            AcademicAnalyticsReadPort readPort,
            ExcelReportGeneratorPort excelGenerator) {
        return new GenerateActivityNotesExcelReportUseCaseImpl(readPort, excelGenerator);
    }

    @Bean
    public GenerateExamNotesExcelReportUseCase generateExamNotesExcelReportUseCase(
            AcademicAnalyticsReadPort readPort,
            ExcelReportGeneratorPort excelGenerator) {
        return new GenerateExamNotesExcelReportUseCaseImpl(readPort, excelGenerator);
    }

    @Bean
    public GenerateUniversitiesResultsExcelReportUseCase generateUniversitiesResultsExcelReportUseCase(
            AcademicAnalyticsReadPort readPort,
            ExcelReportGeneratorPort excelGenerator) {
        return new GenerateUniversitiesResultsExcelReportUseCaseImpl(readPort, excelGenerator);
    }

    @Bean
    public GenerateUniversityCoursesResultsExcelReportUseCase generateUniversityCoursesResultsExcelReportUseCase(
            AcademicAnalyticsReadPort readPort,
            ExcelReportGeneratorPort excelGenerator) {
        return new GenerateUniversityCoursesResultsExcelReportUseCaseImpl(readPort, excelGenerator);
    }

    @Bean
    public GenerateStudentAcademicPdfReportUseCase generateStudentAcademicPdfReportUseCase(
            AcademicAnalyticsReadPort readPort,
            PdfReportGeneratorPort pdfGenerator) {
        return new GenerateStudentAcademicPdfReportUseCaseImpl(readPort, pdfGenerator);
    }

    @Bean
    public ExportCourseReportUseCase exportCourseReportUseCase(AcademicAnalyticsReadPort readPort,
                                                               ExcelReportGeneratorPort excelGenerator,
                                                               PdfReportGeneratorPort pdfGenerator) {
        return new ExportCourseReportUseCaseImpl(readPort, excelGenerator, pdfGenerator);
    }
}
