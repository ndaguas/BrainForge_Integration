package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ActivityNoteReportRowView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateActivityNotesExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Transactional(readOnly = true)
public class GenerateActivityNotesExcelReportUseCaseImpl implements GenerateActivityNotesExcelReportUseCase {

    private final AcademicAnalyticsReadPort readPort;
    private final ExcelReportGeneratorPort excelGenerator;

    public GenerateActivityNotesExcelReportUseCaseImpl(AcademicAnalyticsReadPort readPort,
                                                       ExcelReportGeneratorPort excelGenerator) {
        this.readPort = readPort;
        this.excelGenerator = excelGenerator;
    }

    @Override
    public ReportDocument execute(UUID activityId,
                                  UUID courseId,
                                  UUID studentId,
                                  String status,
                                  AuthenticatedUser requester) {
        if (courseId != null) {
            AnalyticsQuerySupport.ensureCanAccessCourse(readPort, courseId, requester);
        }
        String normalizedStatus = (status != null && !status.isBlank()) ? status.trim().toLowerCase(Locale.ROOT) : null;
        List<ActivityNoteReportRowView> notes = readPort.listActivityNotesForReport(activityId, courseId, studentId, normalizedStatus);

        List<String> headers = List.of(
                "Curso", "Actividad", "Estudiante", "Correo", "Intento #",
                "Estado", "Nota", "Aciertos", "Total Preguntas", "Inicio", "Entrega"
        );
        List<List<Object>> rows = notes.stream()
                .map(n -> List.<Object>of(
                        AnalyticsQuerySupport.fmtText(n.courseTitle()),
                        AnalyticsQuerySupport.fmtText(n.activityTitle()),
                        AnalyticsQuerySupport.fmtText(n.studentName()),
                        AnalyticsQuerySupport.fmtText(n.studentEmail()),
                        n.attemptNumber(),
                        AnalyticsQuerySupport.fmtText(n.deliveryStatus()),
                        n.score() != null ? n.score() : "-",
                        n.correctCount(),
                        n.totalCount(),
                        AnalyticsQuerySupport.fmtDate(n.startedAt()),
                        AnalyticsQuerySupport.fmtDate(n.completedAt())
                ))
                .toList();
        byte[] content = excelGenerator.generateWorkbook("Notas Actividades", headers, rows);
        return new ReportDocument("reporte-notas-actividades.xlsx", AnalyticsQuerySupport.XLSX_MIME, content);
    }
}
