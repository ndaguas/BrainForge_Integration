package com.uce.brainForge.backEnd.analytics.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.analytics.application.query.dto.CourseAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.CoursePerformanceView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.ReportDocument;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentAcademicInfoView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ExportCourseReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateActivityNotesExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateCourseStudentsExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateExamNotesExcelReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GenerateStudentAcademicPdfReportUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetCourseAcademicInformationUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.GetStudentAcademicInfoUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListCoursePerformanceUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListCourseStudentsAcademicInfoUseCase;
import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/analytics")
@Tag(name = "Course Analytics & Reports", description = "Course/student academic tracking and Excel/PDF report exports")
public class CourseAnalyticsController {

    private final ListCoursePerformanceUseCase listCoursePerformanceUseCase;
    private final GetCourseAcademicInformationUseCase getCourseAcademicInformationUseCase;
    private final ListCourseStudentsAcademicInfoUseCase listCourseStudentsAcademicInfoUseCase;
    private final GetStudentAcademicInfoUseCase getStudentAcademicInfoUseCase;
    private final GenerateCourseStudentsExcelReportUseCase generateCourseStudentsExcelReportUseCase;
    private final GenerateActivityNotesExcelReportUseCase generateActivityNotesExcelReportUseCase;
    private final GenerateExamNotesExcelReportUseCase generateExamNotesExcelReportUseCase;
    private final GenerateStudentAcademicPdfReportUseCase generateStudentAcademicPdfReportUseCase;
    private final ExportCourseReportUseCase exportCourseReportUseCase;
    private final SecurityUtils securityUtils;

    public CourseAnalyticsController(ListCoursePerformanceUseCase listCoursePerformanceUseCase,
                                     GetCourseAcademicInformationUseCase getCourseAcademicInformationUseCase,
                                     ListCourseStudentsAcademicInfoUseCase listCourseStudentsAcademicInfoUseCase,
                                     GetStudentAcademicInfoUseCase getStudentAcademicInfoUseCase,
                                     GenerateCourseStudentsExcelReportUseCase generateCourseStudentsExcelReportUseCase,
                                     GenerateActivityNotesExcelReportUseCase generateActivityNotesExcelReportUseCase,
                                     GenerateExamNotesExcelReportUseCase generateExamNotesExcelReportUseCase,
                                     GenerateStudentAcademicPdfReportUseCase generateStudentAcademicPdfReportUseCase,
                                     ExportCourseReportUseCase exportCourseReportUseCase,
                                     SecurityUtils securityUtils) {
        this.listCoursePerformanceUseCase = listCoursePerformanceUseCase;
        this.getCourseAcademicInformationUseCase = getCourseAcademicInformationUseCase;
        this.listCourseStudentsAcademicInfoUseCase = listCourseStudentsAcademicInfoUseCase;
        this.getStudentAcademicInfoUseCase = getStudentAcademicInfoUseCase;
        this.generateCourseStudentsExcelReportUseCase = generateCourseStudentsExcelReportUseCase;
        this.generateActivityNotesExcelReportUseCase = generateActivityNotesExcelReportUseCase;
        this.generateExamNotesExcelReportUseCase = generateExamNotesExcelReportUseCase;
        this.generateStudentAcademicPdfReportUseCase = generateStudentAcademicPdfReportUseCase;
        this.exportCourseReportUseCase = exportCourseReportUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/courses/performance")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List course performance metrics (scoped to managed courses for professors)")
    public ResponseEntity<List<CoursePerformanceView>> listCoursePerformance(
            @RequestParam(required = false) UUID academicPeriodId,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(listCoursePerformanceUseCase.execute(academicPeriodId, requester));
    }

    @GetMapping("/courses/{courseId}/academic-info")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Get consolidated academic information for a course")
    public ResponseEntity<CourseAcademicInfoView> getCourseAcademicInfo(
            @PathVariable UUID courseId,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(getCourseAcademicInformationUseCase.execute(courseId, requester));
    }

    @GetMapping("/courses/{courseId}/students")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List and filter academic performance of students enrolled in a course")
    public ResponseEntity<List<StudentAcademicInfoView>> listCourseStudents(
            @PathVariable UUID courseId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean accessEnabled,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(listCourseStudentsAcademicInfoUseCase.execute(courseId, q, accessEnabled, requester));
    }

    @GetMapping("/courses/{courseId}/students/export")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Export course students academic info as Excel (.xlsx)")
    public ResponseEntity<byte[]> exportCourseStudents(
            @PathVariable UUID courseId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Boolean accessEnabled,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return toFileResponse(generateCourseStudentsExcelReportUseCase.execute(courseId, q, accessEnabled, requester));
    }

    @GetMapping("/courses/{courseId}/students/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN', 'STUDENT')")
    @Operation(summary = "Get academic summary of a student within a course (students restricted to self)")
    public ResponseEntity<StudentAcademicInfoView> getStudentAcademicInfo(
            @PathVariable UUID courseId,
            @PathVariable UUID studentId,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(getStudentAcademicInfoUseCase.execute(courseId, studentId, requester));
    }

    @GetMapping("/courses/{courseId}/students/{studentId}/report")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN', 'STUDENT')")
    @Operation(summary = "Generate individual student academic report as PDF")
    public ResponseEntity<byte[]> generateStudentPdfReport(
            @PathVariable UUID courseId,
            @PathVariable UUID studentId,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return toFileResponse(generateStudentAcademicPdfReportUseCase.execute(courseId, studentId, requester));
    }

    @GetMapping("/courses/{courseId}/export")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Export full course academic report in PDF or Excel format (format=pdf|xlsx)")
    public ResponseEntity<byte[]> exportCourseReport(
            @PathVariable UUID courseId,
            @RequestParam(defaultValue = "pdf") String format,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return toFileResponse(exportCourseReportUseCase.execute(courseId, format, requester));
    }

    @GetMapping("/activities/notes/export")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Export activity notes/attempts as Excel (.xlsx)")
    public ResponseEntity<byte[]> exportActivityNotes(
            @RequestParam(required = false) UUID activityId,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) String status,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return toFileResponse(generateActivityNotesExcelReportUseCase
                .execute(activityId, courseId, studentId, status, requester));
    }

    @GetMapping("/evaluations/notes/export")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Export evaluation notes/attempts as Excel (.xlsx)")
    public ResponseEntity<byte[]> exportExamNotes(
            @RequestParam(required = false) UUID evaluationId,
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) String status,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return toFileResponse(generateExamNotesExcelReportUseCase
                .execute(evaluationId, courseId, studentId, status, requester));
    }

    private ResponseEntity<byte[]> toFileResponse(ReportDocument doc) {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + doc.filename())
                .contentType(MediaType.parseMediaType(doc.contentType()))
                .body(doc.content());
    }
}
