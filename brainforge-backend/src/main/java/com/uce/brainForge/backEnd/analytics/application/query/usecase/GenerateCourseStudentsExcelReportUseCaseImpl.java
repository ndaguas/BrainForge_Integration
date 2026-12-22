package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateCourseStudentsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Transactional(readOnly = true)
public class GenerateCourseStudentsExcelReportUseCaseImpl implements GenerateCourseStudentsExcelReportUseCase {

    private final AcademicAnalyticsReadPort readPort;
    private final ExcelReportGeneratorPort excelGenerator;

    public GenerateCourseStudentsExcelReportUseCaseImpl(AcademicAnalyticsReadPort readPort,
                                                        ExcelReportGeneratorPort excelGenerator) {
        this.readPort = readPort;
        this.excelGenerator = excelGenerator;
    }

    @Override
    public ReportDocument execute(UUID courseId, String query, Boolean accessEnabled, AuthenticatedUser requester) {
        AnalyticsQuerySupport.ensureCanAccessCourse(readPort, courseId, requester);
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        List<StudentAcademicInfoView> students = readPort.listCourseStudentsAcademicInfo(courseId, normalized, accessEnabled);

        List<String> headers = List.of(
                "Curso", "Estudiante", "Correo", "Matricula", "Acceso Activo",
                "Actividades Completadas", "Total Actividades", "Progreso (%)",
                "Promedio Actividades", "Evaluaciones Realizadas", "Total Evaluaciones",
                "Promedio Evaluaciones", "Evaluaciones Aprobadas"
        );
        List<List<Object>> rows = students.stream()
                .map(s -> List.<Object>of(
                        AnalyticsQuerySupport.fmtText(s.courseTitle()),
                        AnalyticsQuerySupport.fmtText(s.fullName()),
                        AnalyticsQuerySupport.fmtText(s.email()),
                        AnalyticsQuerySupport.fmtText(s.enrollmentNumber()),
                        s.accessEnabled() ? "Si" : "No",
                        s.completedActivities(),
                        s.totalActivities(),
                        s.averageProgressPct() != null ? s.averageProgressPct() : 0,
                        s.averageActivityScore() != null ? s.averageActivityScore() : 0,
                        s.completedEvaluations(),
                        s.totalEvaluations(),
                        s.averageEvaluationScore() != null ? s.averageEvaluationScore() : 0,
                        s.passedEvaluations()
                ))
                .toList();
        byte[] content = excelGenerator.generateWorkbook("Estudiantes", headers, rows);
        return new ReportDocument("reporte-estudiantes-curso-" + courseId + ".xlsx",
                AnalyticsQuerySupport.XLSX_MIME, content);
    }
}
