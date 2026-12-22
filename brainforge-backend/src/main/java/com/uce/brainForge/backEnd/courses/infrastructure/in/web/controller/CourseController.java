package com.uce.brainForge.backEnd.courses.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.command.dto.CreateCourseCommand;
import com.uce.brainForge.backEnd.courses.application.command.dto.UpdateCourseCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.CreateCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.DeleteCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.EnrollStudentByCodeUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.EnrollStudentInCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.RemoveStudentFromCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.SetCourseStudentAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.UpdateCourseUseCase;
import com.uce.brainForge.backEnd.courses.application.query.dto.CourseStatisticsView;
import com.uce.brainForge.backEnd.courses.application.query.port.in.CheckStudentCourseAccessUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseByCodeUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseByIdUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseStatisticsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCourseStudentsUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCoursesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListMyCoursesUseCase;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request.CreateCourseRequest;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request.EnrollByCodeRequest;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request.StudentAccessToggleRequest;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request.UpdateCourseRequest;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response.AccessCheckResponse;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response.CourseResponse;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response.CourseStudentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/courses")
@Tag(name = "Courses", description = "Course management, enrollments, and course statistics")
public class CourseController {

    private final CreateCourseUseCase createCourseUseCase;
    private final UpdateCourseUseCase updateCourseUseCase;
    private final DeleteCourseUseCase deleteCourseUseCase;
    private final EnrollStudentInCourseUseCase enrollStudentInCourseUseCase;
    private final EnrollStudentByCodeUseCase enrollStudentByCodeUseCase;
    private final SetCourseStudentAccessUseCase setCourseStudentAccessUseCase;
    private final RemoveStudentFromCourseUseCase removeStudentFromCourseUseCase;
    private final GetCourseByIdUseCase getCourseByIdUseCase;
    private final GetCourseByCodeUseCase getCourseByCodeUseCase;
    private final ListCoursesUseCase listCoursesUseCase;
    private final ListMyCoursesUseCase listMyCoursesUseCase;
    private final ListCourseStudentsUseCase listCourseStudentsUseCase;
    private final CheckStudentCourseAccessUseCase checkStudentCourseAccessUseCase;
    private final GetCourseStatisticsUseCase getCourseStatisticsUseCase;
    private final SecurityUtils securityUtils;

    public CourseController(CreateCourseUseCase createCourseUseCase,
                            UpdateCourseUseCase updateCourseUseCase,
                            DeleteCourseUseCase deleteCourseUseCase,
                            EnrollStudentInCourseUseCase enrollStudentInCourseUseCase,
                            EnrollStudentByCodeUseCase enrollStudentByCodeUseCase,
                            SetCourseStudentAccessUseCase setCourseStudentAccessUseCase,
                            RemoveStudentFromCourseUseCase removeStudentFromCourseUseCase,
                            GetCourseByIdUseCase getCourseByIdUseCase,
                            GetCourseByCodeUseCase getCourseByCodeUseCase,
                            ListCoursesUseCase listCoursesUseCase,
                            ListMyCoursesUseCase listMyCoursesUseCase,
                            ListCourseStudentsUseCase listCourseStudentsUseCase,
                            CheckStudentCourseAccessUseCase checkStudentCourseAccessUseCase,
                            GetCourseStatisticsUseCase getCourseStatisticsUseCase,
                            SecurityUtils securityUtils) {
        this.createCourseUseCase = createCourseUseCase;
        this.updateCourseUseCase = updateCourseUseCase;
        this.deleteCourseUseCase = deleteCourseUseCase;
        this.enrollStudentInCourseUseCase = enrollStudentInCourseUseCase;
        this.enrollStudentByCodeUseCase = enrollStudentByCodeUseCase;
        this.setCourseStudentAccessUseCase = setCourseStudentAccessUseCase;
        this.removeStudentFromCourseUseCase = removeStudentFromCourseUseCase;
        this.getCourseByIdUseCase = getCourseByIdUseCase;
        this.getCourseByCodeUseCase = getCourseByCodeUseCase;
        this.listCoursesUseCase = listCoursesUseCase;
        this.listMyCoursesUseCase = listMyCoursesUseCase;
        this.listCourseStudentsUseCase = listCourseStudentsUseCase;
        this.checkStudentCourseAccessUseCase = checkStudentCourseAccessUseCase;
        this.getCourseStatisticsUseCase = getCourseStatisticsUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @Operation(summary = "Search and list courses (paginated)")
    public ResponseEntity<PageResult<CourseResponse>> list(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) UUID academicPeriodId,
            @RequestParam(required = false) UUID professorId,
            @RequestParam(required = false) UUID institutionId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = listCoursesUseCase.execute(
                q, academicPeriodId, professorId, institutionId, active, PageQuery.of(page, size))
                .map(CourseResponse::fromView);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/my")
    @Operation(summary = "List courses for the authenticated user (enrolled if student, managed if professor/admin)")
    public ResponseEntity<PageResult<CourseResponse>> listMine(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        AuthenticatedUser current = securityUtils.requireCurrentUser(authentication);
        var result = listMyCoursesUseCase.execute(current, PageQuery.of(page, size))
                .map(CourseResponse::fromView);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a course by ID")
    public ResponseEntity<CourseResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(CourseResponse.fromView(getCourseByIdUseCase.execute(id)));
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get a course by unique code")
    public ResponseEntity<CourseResponse> getByCode(@PathVariable String code) {
        return ResponseEntity.ok(CourseResponse.fromView(getCourseByCodeUseCase.execute(code)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Create a new course")
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CreateCourseRequest request,
                                                 Authentication authentication) {
        UUID creatorId = securityUtils.requireUserId(authentication);
        var created = createCourseUseCase.execute(new CreateCourseCommand(
                request.title(), request.description(), request.academicPeriodId(),
                request.institutionId(), request.departmentId(), request.professorId(),
                creatorId, request.paralelo(), request.code()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(CourseResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Update a course")
    public ResponseEntity<CourseResponse> update(@PathVariable UUID id,
                                                 @Valid @RequestBody UpdateCourseRequest request,
                                                 Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var updated = updateCourseUseCase.execute(new UpdateCourseCommand(
                id, request.title(), request.description(), request.academicPeriodId(),
                request.institutionId(), request.departmentId(), request.professorId(),
                request.paralelo(), request.active(), requester
        ));
        return ResponseEntity.ok(CourseResponse.fromDomain(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Delete a course")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        deleteCourseUseCase.execute(id, requester);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{courseId}/statistics")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Get course statistics")
    public ResponseEntity<CourseStatisticsView> getStatistics(@PathVariable UUID courseId, Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(getCourseStatisticsUseCase.execute(courseId, requester));
    }

    @GetMapping("/{courseId}/students")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "List enrolled students of a course (paginated)")
    public ResponseEntity<PageResult<CourseStudentResponse>> listStudents(
            @PathVariable UUID courseId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var result = listCourseStudentsUseCase.execute(courseId, requester, PageQuery.of(page, size))
                .map(CourseStudentResponse::fromView);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{courseId}/students/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Enroll a student into a course")
    public ResponseEntity<CourseStudentResponse> enrollStudent(@PathVariable UUID courseId,
                                                               @PathVariable UUID studentId,
                                                               Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var enrollment = enrollStudentInCourseUseCase.execute(courseId, studentId, requester);
        return ResponseEntity.status(HttpStatus.CREATED).body(CourseStudentResponse.fromDomain(enrollment));
    }

    @PostMapping("/enroll")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Self-enroll into a course using its unique course code")
    public ResponseEntity<CourseStudentResponse> selfEnroll(@Valid @RequestBody EnrollByCodeRequest request,
                                                            Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        var enrollment = enrollStudentByCodeUseCase.execute(request.courseCode(), studentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(CourseStudentResponse.fromDomain(enrollment));
    }

    @PatchMapping("/{courseId}/students/{studentId}/access")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Enable or disable a student's course access")
    public ResponseEntity<CourseStudentResponse> toggleStudentAccess(@PathVariable UUID courseId,
                                                                     @PathVariable UUID studentId,
                                                                     @Valid @RequestBody StudentAccessToggleRequest request,
                                                                     Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var updated = setCourseStudentAccessUseCase.execute(courseId, studentId, request.accessEnabled(), requester);
        return ResponseEntity.ok(CourseStudentResponse.fromDomain(updated));
    }

    @DeleteMapping("/{courseId}/students/{studentId}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Remove a student from a course")
    public ResponseEntity<Void> removeStudent(@PathVariable UUID courseId,
                                              @PathVariable UUID studentId,
                                              Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        removeStudentFromCourseUseCase.execute(courseId, studentId, requester);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{courseId}/access-check")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Check whether the authenticated student has active access to a course")
    public ResponseEntity<AccessCheckResponse> checkAccess(@PathVariable UUID courseId, Authentication authentication) {
        UUID studentId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(new AccessCheckResponse(checkStudentCourseAccessUseCase.execute(courseId, studentId)));
    }
}
