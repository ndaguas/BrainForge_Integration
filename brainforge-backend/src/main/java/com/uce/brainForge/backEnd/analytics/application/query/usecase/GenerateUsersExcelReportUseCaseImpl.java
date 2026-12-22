package com.uce.brainForge.backEnd.analytics.application.query.usecase;

import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.dto.UserReportRowView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUsersExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.AcademicAnalyticsReadPort;
import com.uce.brainForge.backEnd.analytics.application.query.port.out.ExcelReportGeneratorPort;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional(readOnly = true)
public class GenerateUsersExcelReportUseCaseImpl implements GenerateUsersExcelReportUseCase {

    private final AcademicAnalyticsReadPort readPort;
    private final ExcelReportGeneratorPort excelGenerator;

    public GenerateUsersExcelReportUseCaseImpl(AcademicAnalyticsReadPort readPort,
                                               ExcelReportGeneratorPort excelGenerator) {
        this.readPort = readPort;
        this.excelGenerator = excelGenerator;
    }

    @Override
    public ReportDocument execute(String query, UserRole role, Boolean active) {
        String normalized = (query != null && !query.isBlank()) ? query.trim() : null;
        List<UserReportRowView> users = readPort.listUsersForReport(normalized, role, active);
        List<String> headers = List.of(
                "ID", "Nombre Completo", "Correo", "Rol", "Institucion",
                "Departamento", "Activo", "Correo Verificado", "Ultimo Acceso", "Creado"
        );
        List<List<Object>> rows = users.stream()
                .map(u -> List.<Object>of(
                        u.userId().toString(),
                        AnalyticsQuerySupport.fmtText(u.fullName()),
                        AnalyticsQuerySupport.fmtText(u.email()),
                        AnalyticsQuerySupport.fmtText(u.role()),
                        AnalyticsQuerySupport.fmtText(u.institutionName()),
                        AnalyticsQuerySupport.fmtText(u.departmentName()),
                        u.active() ? "Si" : "No",
                        u.emailVerified() ? "Si" : "No",
                        AnalyticsQuerySupport.fmtDate(u.lastLogin()),
                        AnalyticsQuerySupport.fmtDate(u.createdAt())
                ))
                .toList();
        byte[] content = excelGenerator.generateWorkbook("Usuarios", headers, rows);
        return new ReportDocument("reporte-usuarios.xlsx", AnalyticsQuerySupport.XLSX_MIME, content);
    }
}
