package com.uce.brainForge.backEnd.courses.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.courses.application.command.dto.CreateCourseModuleCommand;
import com.uce.brainForge.backEnd.courses.application.command.dto.UpdateCourseModuleCommand;
import com.uce.brainForge.backEnd.courses.application.command.port.in.CreateCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.DeleteCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.application.command.port.in.UpdateCourseModuleUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.GetCourseModuleByIdUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListAllCourseModulesUseCase;
import com.uce.brainForge.backEnd.courses.application.query.port.in.ListCourseModulesUseCase;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.request.CourseModuleRequest;
import com.uce.brainForge.backEnd.courses.infrastructure.in.web.dto.response.CourseModuleResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@Tag(name = "Course Modules", description = "Course module catalog and ordering")
public class CourseModuleController {

    private final CreateCourseModuleUseCase createCourseModuleUseCase;
    private final UpdateCourseModuleUseCase updateCourseModuleUseCase;
    private final DeleteCourseModuleUseCase deleteCourseModuleUseCase;
    private final GetCourseModuleByIdUseCase getCourseModuleByIdUseCase;
    private final ListCourseModulesUseCase listCourseModulesUseCase;
    private final ListAllCourseModulesUseCase listAllCourseModulesUseCase;
    private final SecurityUtils securityUtils;

    public CourseModuleController(CreateCourseModuleUseCase createCourseModuleUseCase,
                                  UpdateCourseModuleUseCase updateCourseModuleUseCase,
                                  DeleteCourseModuleUseCase deleteCourseModuleUseCase,
                                  GetCourseModuleByIdUseCase getCourseModuleByIdUseCase,
                                  ListCourseModulesUseCase listCourseModulesUseCase,
                                  ListAllCourseModulesUseCase listAllCourseModulesUseCase,
                                  SecurityUtils securityUtils) {
        this.createCourseModuleUseCase = createCourseModuleUseCase;
        this.updateCourseModuleUseCase = updateCourseModuleUseCase;
        this.deleteCourseModuleUseCase = deleteCourseModuleUseCase;
        this.getCourseModuleByIdUseCase = getCourseModuleByIdUseCase;
        this.listCourseModulesUseCase = listCourseModulesUseCase;
        this.listAllCourseModulesUseCase = listAllCourseModulesUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/course-modules")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "List and filter all course modules (paginated)")
    public ResponseEntity<PageResult<CourseModuleResponse>> listAll(
            @RequestParam(required = false) UUID courseId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listAllCourseModulesUseCase
                .execute(courseId, active, q, PageQuery.of(page, size))
                .map(CourseModuleResponse::fromView));
    }

    @GetMapping("/courses/{courseId}/modules")
    @Operation(summary = "List all modules of a course ordered by orderIndex")
    public ResponseEntity<List<CourseModuleResponse>> listByCourse(@PathVariable UUID courseId) {
        List<CourseModuleResponse> modules = listCourseModulesUseCase.execute(courseId)
                .stream()
                .map(CourseModuleResponse::fromView)
                .toList();
        return ResponseEntity.ok(modules);
    }

    @GetMapping("/course-modules/{id}")
    @Operation(summary = "Get a course module by ID")
    public ResponseEntity<CourseModuleResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(CourseModuleResponse.fromView(getCourseModuleByIdUseCase.execute(id)));
    }

    @PostMapping("/courses/{courseId}/modules")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Create a new module inside a course")
    public ResponseEntity<CourseModuleResponse> create(@PathVariable UUID courseId,
                                                       @Valid @RequestBody CourseModuleRequest request,
                                                       Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var created = createCourseModuleUseCase.execute(new CreateCourseModuleCommand(
                courseId, request.moduleKey(), request.title(), request.description(),
                request.orderIndex(), request.disponibilidadTecnica(), requester
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(CourseModuleResponse.fromDomain(created));
    }

    @PutMapping("/course-modules/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Update a course module")
    public ResponseEntity<CourseModuleResponse> update(@PathVariable UUID id,
                                                       @Valid @RequestBody CourseModuleRequest request,
                                                       Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        var updated = updateCourseModuleUseCase.execute(new UpdateCourseModuleCommand(
                id, request.moduleKey(), request.title(), request.description(),
                request.orderIndex(), request.disponibilidadTecnica(), request.active(), requester
        ));
        return ResponseEntity.ok(CourseModuleResponse.fromDomain(updated));
    }

    @DeleteMapping("/course-modules/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Delete a course module")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        deleteCourseModuleUseCase.execute(id, requester);
        return ResponseEntity.noContent().build();
    }
}
