package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUniversitiesResultsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional(readOnly = true)
public class GenerateUniversitiesResultsExcelReportUseCaseImpl implements GenerateUniversitiesResultsExcelReportUseCase {

    private final AcademicAnalyticsReadPort readPort;
    private final ExcelReportGeneratorPort excelGenerator;

    public GenerateUniversitiesResultsExcelReportUseCaseImpl(AcademicAnalyticsReadPort readPort,
                                                             ExcelReportGeneratorPort excelGenerator) {
        this.readPort = readPort;
        this.excelGenerator = excelGenerator;
    }

    @Override
    public ReportDocument execute(String query, Boolean active) {
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        List<UniversityAcademicResultView> results = readPort.listUniversityAcademicResults(normalized, active);

        List<String> headers = List.of(
                "Institucion", "Codigo", "Campus", "Ciudad", "Activa",
                "Departamentos", "Cursos", "Profesores", "Estudiantes",
                "Intentos Actividades", "Intentos Evaluaciones",
                "Promedio Actividades", "Promedio Evaluaciones", "Tasa Aprobacion (%)"
        );
        List<List<Object>> rows = results.stream()
                .map(r -> List.<Object>of(
                        AnalyticsQuerySupport.fmtText(r.institutionName()),
                        AnalyticsQuerySupport.fmtText(r.institutionCode()),
                        AnalyticsQuerySupport.fmtText(r.campus()),
                        AnalyticsQuerySupport.fmtText(r.city()),
                        r.active() ? "Si" : "No",
                        r.totalDepartments(),
                        r.totalCourses(),
                        r.totalProfessors(),
                        r.totalStudents(),
                        r.totalActivityAttempts(),
                        r.totalEvaluationAttempts(),
                        r.averageActivityScore() != null ? r.averageActivityScore() : 0,
                        r.averageEvaluationScore() != null ? r.averageEvaluationScore() : 0,
                        r.passRatePct() != null ? r.passRatePct() : 0
                ))
                .toList();
        byte[] content = excelGenerator.generateWorkbook("Resultados Universidades", headers, rows);
        return new ReportDocument("reporte-resultados-universidades.xlsx", AnalyticsQuerySupport.XLSX_MIME, content);
    }
}
