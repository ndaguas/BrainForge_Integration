package com.uce.brainForge.backEnd.analytics.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.analytics.application.query.dto.GlobalAcademicSummaryView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.UniversityCourseAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUniversitiesResultsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUniversityCoursesResultsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateUsersExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetGlobalAcademicSummaryUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetUniversityAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListUniversitiesAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListUniversityCoursesAcademicResultsUseCase;
import com.uce.brainForge.backEnd.common.shared.UserRole;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin Analytics & Reports", description = "Global KPIs, institutional academic metrics, and Excel exports")
public class AdminAnalyticsController {

    private final GetGlobalAcademicSummaryUseCase getGlobalAcademicSummaryUseCase;
    private final ListUniversitiesAcademicResultsUseCase listUniversitiesAcademicResultsUseCase;
    private final GetUniversityAcademicResultsUseCase getUniversityAcademicResultsUseCase;
    private final ListUniversityCoursesAcademicResultsUseCase listUniversityCoursesAcademicResultsUseCase;
    private final GenerateUsersExcelReportUseCase generateUsersExcelReportUseCase;
    private final GenerateUniversitiesResultsExcelReportUseCase generateUniversitiesResultsExcelReportUseCase;
    private final GenerateUniversityCoursesResultsExcelReportUseCase generateUniversityCoursesResultsExcelReportUseCase;

    public AdminAnalyticsController(
            GetGlobalAcademicSummaryUseCase getGlobalAcademicSummaryUseCase,
            ListUniversitiesAcademicResultsUseCase listUniversitiesAcademicResultsUseCase,
            GetUniversityAcademicResultsUseCase getUniversityAcademicResultsUseCase,
            ListUniversityCoursesAcademicResultsUseCase listUniversityCoursesAcademicResultsUseCase,
            GenerateUsersExcelReportUseCase generateUsersExcelReportUseCase,
            GenerateUniversitiesResultsExcelReportUseCase generateUniversitiesResultsExcelReportUseCase,
            GenerateUniversityCoursesResultsExcelReportUseCase generateUniversityCoursesResultsExcelReportUseCase) {
        this.getGlobalAcademicSummaryUseCase = getGlobalAcademicSummaryUseCase;
        this.listUniversitiesAcademicResultsUseCase = listUniversitiesAcademicResultsUseCase;
        this.getUniversityAcademicResultsUseCase = getUniversityAcademicResultsUseCase;
        this.listUniversityCoursesAcademicResultsUseCase = listUniversityCoursesAcademicResultsUseCase;
        this.generateUsersExcelReportUseCase = generateUsersExcelReportUseCase;
        this.generateUniversitiesResultsExcelReportUseCase = generateUniversitiesResultsExcelReportUseCase;
        this.generateUniversityCoursesResultsExcelReportUseCase = generateUniversityCoursesResultsExcelReportUseCase;
    }

    @GetMapping("/summary")
    @Operation(summary = "Get global platform academic summary KPIs")
    public ResponseEntity<GlobalAcademicSummaryView> getGlobalSummary() {
        return ResponseEntity.ok(getGlobalAcademicSummaryUseCase.execute());
    }

    @GetMapping("/universities")
    @Operation(summary = "List and filter academic results across all universities")
    public ResponseEntity<List<UniversityAcademicResultView>> listUniversities(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(listUniversitiesAcademicResultsUseCase.execute(q, active));
    }

    @GetMapping("/universities/export")
    @Operation(summary = "Export all universities academic results as Excel (.xlsx)")
    public ResponseEntity<byte[]> exportUniversities(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean active) {
        return toFileResponse(generateUniversitiesResultsExcelReportUseCase.execute(q, active));
    }

    @GetMapping("/universities/{institutionId}")
    @Operation(summary = "Get academic summary and results for a specific university")
    public ResponseEntity<UniversityAcademicResultView> getUniversity(@PathVariable UUID institutionId) {
        return ResponseEntity.ok(getUniversityAcademicResultsUseCase.execute(institutionId));
    }

    @GetMapping("/universities/{institutionId}/courses")
    @Operation(summary = "List and filter academic results for courses of a university")
    public ResponseEntity<List<UniversityCourseAcademicResultView>> listUniversityCourses(
            @PathVariable UUID institutionId,
            @RequestParam(required = false) UUID academicPeriodId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean active) {
        return ResponseEntity.ok(listUniversityCoursesAcademicResultsUseCase
                .execute(institutionId, academicPeriodId, q, active));
    }

    @GetMapping("/universities/{institutionId}/courses/export")
    @Operation(summary = "Export university courses academic results as Excel (.xlsx)")
    public ResponseEntity<byte[]> exportUniversityCourses(
            @PathVariable UUID institutionId,
            @RequestParam(required = false) UUID academicPeriodId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean active) {
        return toFileResponse(generateUniversityCoursesResultsExcelReportUseCase
                .execute(institutionId, academicPeriodId, q, active));
    }

    @GetMapping("/users/export")
    @Operation(summary = "Export users directory as Excel (.xlsx)")
    public ResponseEntity<byte[]> exportUsers(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean active) {
        return toFileResponse(generateUsersExcelReportUseCase.execute(q, role, active));
    }

    private ResponseEntity<byte[]> toFileResponse(ReportDocument doc) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + doc.filename())
                .contentType(MediaType.parseMediaType(doc.contentType()))
                .body(doc.content());
    }
}
