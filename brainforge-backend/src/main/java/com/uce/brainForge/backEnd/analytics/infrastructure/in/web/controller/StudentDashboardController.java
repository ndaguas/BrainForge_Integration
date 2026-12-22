package com.uce.brainForge.backEnd.analytics.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentActivityItemView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseAcademicResultView;
import com.uce.brainForge.backEnd.analytics.application.query.dto.StudentCourseProgressView;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentAllActivitiesUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentCourseAcademicResultsUseCase;
import com.uce.brainForge.backEnd.analytics.application.query.port.in.ListStudentCoursesProgressUseCase;
import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/students/me")
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "Student Dashboard", description = "Consolidated student course progress, activities, and academic results")
public class StudentDashboardController {

    private final ListStudentCoursesProgressUseCase listStudentCoursesProgressUseCase;
    private final ListStudentAllActivitiesUseCase listStudentAllActivitiesUseCase;
    private final ListStudentCourseAcademicResultsUseCase listStudentCourseAcademicResultsUseCase;
    private final SecurityUtils securityUtils;

    public StudentDashboardController(ListStudentCoursesProgressUseCase listStudentCoursesProgressUseCase,
                                      ListStudentAllActivitiesUseCase listStudentAllActivitiesUseCase,
                                      ListStudentCourseAcademicResultsUseCase listStudentCourseAcademicResultsUseCase,
                                      SecurityUtils securityUtils) {
        this.listStudentCoursesProgressUseCase = listStudentCoursesProgressUseCase;
        this.listStudentAllActivitiesUseCase = listStudentAllActivitiesUseCase;
        this.listStudentCourseAcademicResultsUseCase = listStudentCourseAcademicResultsUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/courses")
    @Operation(summary = "List authenticated student's enrolled courses with consolidated progress and scores")
    public ResponseEntity<List<StudentCourseProgressView>> listMyCoursesProgress(Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listStudentCoursesProgressUseCase.execute(studentId));
    }

    @GetMapping("/activities")
    @Operation(summary = "List all enabled activities for the authenticated student across enrolled courses")
    public ResponseEntity<List<StudentActivityItemView>> listMyActivities(
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) String status,
            Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listStudentAllActivitiesUseCase.execute(studentId, courseId, status));
    }

    @GetMapping("/academic-results")
    @Operation(summary = "Load all consolidated activity and evaluation results for the authenticated student")
    public ResponseEntity<List<StudentCourseAcademicResultView>> listMyAcademicResults(
            @RequestParam(required = false) UUID courseId,
            Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listStudentCourseAcademicResultsUseCase.execute(studentId, courseId));
    }
}
