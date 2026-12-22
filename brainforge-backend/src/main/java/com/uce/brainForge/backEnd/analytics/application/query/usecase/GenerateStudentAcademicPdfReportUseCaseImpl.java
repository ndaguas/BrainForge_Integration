package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateStudentAcademicPdfReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.PdfReportGeneratorPort;
import com.uce.brainForge.backEnd.common.domain.exception.ForbiddenException;
import com.uce.brainForge.backEnd.common.domain.exception.ResourceNotFoundException;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Transactional(readOnly = true)
public class GenerateStudentAcademicPdfReportUseCaseImpl implements GenerateStudentAcademicPdfReportUseCase {

    private final AcademicAnalyticsReadPort readPort;
    private final PdfReportGeneratorPort pdfGenerator;

    public GenerateStudentAcademicPdfReportUseCaseImpl(AcademicAnalyticsReadPort readPort,
                                                       PdfReportGeneratorPort pdfGenerator) {
        this.readPort = readPort;
        this.pdfGenerator = pdfGenerator;
    }

    @Override
    public ReportDocument execute(UUID courseId, UUID studentId, AuthenticatedUser requester) {
        if (requester.isStudent()) {
            if (!requester.userId().equals(studentId)) {
                throw new ForbiddenException("STUDENT_REPORT_FORBIDDEN", "Students can only export their own academic report");
            }
        } else {
            AnalyticsQuerySupport.ensureCanAccessCourse(readPort, courseId, requester);
        }

        StudentAcademicInfoView info = readPort.findStudentAcademicInfo(courseId, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("ENROLLMENT_NOT_FOUND",
                        "Student enrollment not found for course: " + courseId));
        List<StudentCourseAcademicResultView> results = readPort.listStudentCourseAcademicResults(studentId, courseId);

        Map<String, String> metadata = new LinkedHashMap<>();
        metadata.put("Estudiante", AnalyticsQuerySupport.fmtText(info.fullName()));
        metadata.put("Correo", AnalyticsQuerySupport.fmtText(info.email()));
        metadata.put("Curso", AnalyticsQuerySupport.fmtText(info.courseTitle()));
        metadata.put("Matricula", AnalyticsQuerySupport.fmtText(info.enrollmentNumber()));
        metadata.put("Progreso Promedio", AnalyticsQuerySupport.fmtDecimal(info.averageProgressPct()) + "%");
        metadata.put("Promedio Actividades", AnalyticsQuerySupport.fmtDecimal(info.averageActivityScore()));
        metadata.put("Promedio Evaluaciones", AnalyticsQuerySupport.fmtDecimal(info.averageEvaluationScore()));

        List<String> headers = List.of("Tipo", "Modulo", "Titulo", "Intentos", "Mejor Nota", "Estado");
        List<List<String>> rows = results.stream()
                .map(r -> List.of(
                        AnalyticsQuerySupport.fmtText(r.itemType()),
                        AnalyticsQuerySupport.fmtText(r.moduleTitle()),
                        AnalyticsQuerySupport.fmtText(r.itemTitle()),
                        r.attemptsUsed() + "/" + r.maxAttempts(),
                        AnalyticsQuerySupport.fmtDecimal(r.bestScore()),
                        r.passed() == null ? "-" : (r.passed() ? "Aprobado" : "Reprobado")
                ))
                .toList();

        byte[] pdf = pdfGenerator.generateTableReport(
                "Reporte Academico Individual",
                "BrainForge - Seguimiento Estudiantil",
                metadata,
                headers,
                rows
        );
        return new ReportDocument("reporte-academico-estudiante-" + studentId + ".pdf",
                AnalyticsQuerySupport.PDF_MIME, pdf);
    }
}
