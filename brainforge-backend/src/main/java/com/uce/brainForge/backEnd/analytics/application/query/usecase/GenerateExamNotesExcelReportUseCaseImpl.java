package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ExamNoteReportRowView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateExamNotesExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class GenerateExamNotesExcelReportUseCaseImpl implements GenerateExamNotesExcelReportUseCase {

    private final AcademicAnalyticsReadPort readPort;
    private final ExcelReportGeneratorPort excelGenerator;

    public GenerateExamNotesExcelReportUseCaseImpl(AcademicAnalyticsReadPort readPort,
                                                   ExcelReportGeneratorPort excelGenerator) {
        this.readPort = readPort;
        this.excelGenerator = excelGenerator;
    }

    @Override
    public ReportDocument execute(UUID evaluationId,
                                  UUID courseId,
                                  UUID studentId,
                                  String status,
                                  AuthenticatedUser requester) {
        if (courseId != null) {
            AnalyticsQuerySupport.ensureCanAccessCourse(readPort, courseId, requester);
        }
        String normalizedStatus = (status != null && !status.isBlank()) ? status.trim().toLowerCase(Locale.ROOT) : null;
        List<ExamNoteReportRowView> notes = readPort.listExamNotesForReport(evaluationId, courseId, studentId, normalizedStatus);

        List<String> headers = List.of(
                "Curso", "Evaluacion", "Estudiante", "Correo", "Intento #",
                "Estado", "Nota", "Nota Minima", "Aprobado", "Aciertos",
                "Total Preguntas", "Tiempo (s)", "Inicio", "Entrega"
        );
        List<List<Object>> rows = notes.stream()
                .map(n -> List.<Object>of(
                        AnalyticsQuerySupport.fmtText(n.courseTitle()),
                        AnalyticsQuerySupport.fmtText(n.evaluationTitle()),
                        AnalyticsQuerySupport.fmtText(n.studentName()),
                        AnalyticsQuerySupport.fmtText(n.studentEmail()),
                        n.attemptNumber(),
                        AnalyticsQuerySupport.fmtText(n.deliveryStatus()),
                        n.score() != null ? n.score() : "-",
                        n.passingScore() != null ? n.passingScore() : "-",
                        n.passed() ? "Si" : "No",
                        n.correctCount(),
                        n.totalCount(),
                        n.timeSpentSeconds() != null ? n.timeSpentSeconds() : 0,
                        AnalyticsQuerySupport.fmtDate(n.startedAt()),
                        AnalyticsQuerySupport.fmtDate(n.completedAt())
                ))
                .toList();
        byte[] content = excelGenerator.generateWorkbook("Notas Evaluaciones", headers, rows);
        return new ReportDocument("reporte-notas-evaluaciones.xlsx", AnalyticsQuerySupport.XLSX_MIME, content);
    }
}
