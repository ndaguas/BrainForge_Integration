package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.CourseAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ExportCourseReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.PdfReportGeneratorPort;
import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Transactional(readOnly = true)
public class ExportCourseReportUseCaseImpl implements ExportCourseReportUseCase {

    private final AcademicAnalyticsReadPort readPort;
    private final ExcelReportGeneratorPort excelGenerator;
    private final PdfReportGeneratorPort pdfGenerator;

    public ExportCourseReportUseCaseImpl(AcademicAnalyticsReadPort readPort,
                                         ExcelReportGeneratorPort excelGenerator,
                                         PdfReportGeneratorPort pdfGenerator) {
        this.readPort = readPort;
        this.excelGenerator = excelGenerator;
        this.pdfGenerator = pdfGenerator;
    }

    @Override
    public ReportDocument execute(UUID courseId, String format, AuthenticatedUser requester) {
        AnalyticsQuerySupport.ensureCanAccessCourse(readPort, courseId, requester);
        CourseAcademicInfoView course = readPort.findCourseAcademicInfo(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("COURSE_NOT_FOUND", "Course not found: " + courseId));
        List<StudentAcademicInfoView> students = readPort.listCourseStudentsAcademicInfo(courseId, null, null);

        String resolvedFormat = (format == null || format.isBlank()) ? "pdf" : format.trim().toLowerCase(Locale.ROOT);
        if ("xlsx".equals(resolvedFormat) || "excel".equals(resolvedFormat)) {
            List<String> headers = List.of(
                    "Estudiante", "Correo", "Matricula", "Progreso (%)",
                    "Actividades", "Prom. Actividades", "Evaluaciones",
                    "Prom. Evaluaciones", "Aprobadas"
            );
            List<List<Object>> rows = students.stream()
                    .map(s -> List.<Object>of(
                            AnalyticsQuerySupport.fmtText(s.fullName()),
                            AnalyticsQuerySupport.fmtText(s.email()),
                            AnalyticsQuerySupport.fmtText(s.enrollmentNumber()),
                            s.averageProgressPct() != null ? s.averageProgressPct() : 0,
                            s.completedActivities() + "/" + s.totalActivities(),
                            s.averageActivityScore() != null ? s.averageActivityScore() : 0,
                            s.completedEvaluations() + "/" + s.totalEvaluations(),
                            s.averageEvaluationScore() != null ? s.averageEvaluationScore() : 0,
                            s.passedEvaluations()
                    ))
                    .toList();
            byte[] xlsx = excelGenerator.generateWorkbook("Reporte Curso", headers, rows);
            return new ReportDocument("reporte-curso-" + course.courseCode() + ".xlsx",
                    AnalyticsQuerySupport.XLSX_MIME, xlsx);
        }

        if ("pdf".equals(resolvedFormat)) {
            Map<String, String> metadata = new LinkedHashMap<>();
            metadata.put("Curso", course.courseTitle() + " (" + course.courseCode() + ")");
            metadata.put("Paralelo", AnalyticsQuerySupport.fmtText(course.paralelo()));
            metadata.put("Periodo", AnalyticsQuerySupport.fmtText(course.academicPeriodName()));
            metadata.put("Profesor", AnalyticsQuerySupport.fmtText(course.professorName()));
            metadata.put("Estudiantes", String.valueOf(course.enrolledStudents()));
            metadata.put("Promedio Actividades", AnalyticsQuerySupport.fmtDecimal(course.averageActivityScore()));
            metadata.put("Promedio Evaluaciones", AnalyticsQuerySupport.fmtDecimal(course.averageEvaluationScore()));
            metadata.put("Tasa Aprobacion", AnalyticsQuerySupport.fmtDecimal(course.evaluationPassRatePct()) + "%");

            List<String> headers = List.of("Estudiante", "Matricula", "Progreso%", "Prom.Act", "Prom.Eval", "Aprob");
            List<List<String>> rows = students.stream()
                    .map(s -> List.of(
                            AnalyticsQuerySupport.fmtText(s.fullName()),
                            AnalyticsQuerySupport.fmtText(s.enrollmentNumber()),
                            AnalyticsQuerySupport.fmtDecimal(s.averageProgressPct()),
                            AnalyticsQuerySupport.fmtDecimal(s.averageActivityScore()),
                            AnalyticsQuerySupport.fmtDecimal(s.averageEvaluationScore()),
                            String.valueOf(s.passedEvaluations())
                    ))
                    .toList();
            byte[] pdf = pdfGenerator.generateTableReport(
                    "Reporte Academico de Curso",
                    course.courseTitle(),
                    metadata,
                    headers,
                    rows
            );
            return new ReportDocument("reporte-curso-" + course.courseCode() + ".pdf",
                    AnalyticsQuerySupport.PDF_MIME, pdf);
        }

        throw new BusinessRuleException("UNSUPPORTED_REPORT_FORMAT",
                "Unsupported report format: " + format + ". Allowed: pdf, xlsx");
    }
}
