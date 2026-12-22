package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityCourseAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUniversityCoursesResultsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class GenerateUniversityCoursesResultsExcelReportUseCaseImpl implements GenerateUniversityCoursesResultsExcelReportUseCase {

    private final AcademicAnalyticsReadPort readPort;
    private final ExcelReportGeneratorPort excelGenerator;

    public GenerateUniversityCoursesResultsExcelReportUseCaseImpl(AcademicAnalyticsReadPort readPort,
                                                                   ExcelReportGeneratorPort excelGenerator) {
        this.readPort = readPort;
        this.excelGenerator = excelGenerator;
    }

    @Override
    public ReportDocument execute(UUID institutionId, UUID academicPeriodId, String query, Boolean active) {
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        List<UniversityCourseAcademicResultView> courses = readPort
                .listUniversityCourseResults(institutionId, academicPeriodId, normalized, active);

        List<String> headers = List.of(
                "Institucion", "Codigo Curso", "Curso", "Paralelo", "Periodo",
                "Profesor", "Activo", "Estudiantes", "Modulos", "Actividades",
                "Evaluaciones", "Promedio Actividades", "Promedio Evaluaciones", "Tasa Aprobacion (%)"
        );
        List<List<Object>> rows = courses.stream()
                .map(c -> List.<Object>of(
                        AnalyticsQuerySupport.fmtText(c.institutionName()),
                        AnalyticsQuerySupport.fmtText(c.courseCode()),
                        AnalyticsQuerySupport.fmtText(c.courseTitle()),
                        AnalyticsQuerySupport.fmtText(c.paralelo()),
                        AnalyticsQuerySupport.fmtText(c.academicPeriodName()),
                        AnalyticsQuerySupport.fmtText(c.professorName()),
                        c.active() ? "Si" : "No",
                        c.enrolledStudents(),
                        c.totalModules(),
                        c.totalActivities(),
                        c.totalEvaluations(),
                        c.averageActivityScore() != null ? c.averageActivityScore() : 0,
                        c.averageEvaluationScore() != null ? c.averageEvaluationScore() : 0,
                        c.passRatePct() != null ? c.passRatePct() : 0
                ))
                .toList();
        byte[] content = excelGenerator.generateWorkbook("Cursos Universidad", headers, rows);
        return new ReportDocument("reporte-cursos-universidad-" + institutionId + ".xlsx",
                AnalyticsQuerySupport.XLSX_MIME, content);
    }
}
