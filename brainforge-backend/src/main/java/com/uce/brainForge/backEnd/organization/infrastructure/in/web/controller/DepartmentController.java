package com.uce.brainForge.backEnd.organization.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.command.dto.CreateDepartmentCommand;
import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateDepartmentCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeDepartmentStatusUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateDepartmentUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetDepartmentByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListDepartmentsUseCase;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request.DepartmentRequest;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request.StatusUpdateRequest;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.response.DepartmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
@RequestMapping("/api/departments")
@Tag(name = "Departments", description = "Academic departments management")
public class DepartmentController {

    private final CreateDepartmentUseCase createDepartmentUseCase;
    private final UpdateDepartmentUseCase updateDepartmentUseCase;
    private final ChangeDepartmentStatusUseCase changeDepartmentStatusUseCase;
    private final DeleteDepartmentUseCase deleteDepartmentUseCase;
    private final GetDepartmentByIdUseCase getDepartmentByIdUseCase;
    private final ListDepartmentsUseCase listDepartmentsUseCase;

    public DepartmentController(CreateDepartmentUseCase createDepartmentUseCase,
                                UpdateDepartmentUseCase updateDepartmentUseCase,
                                ChangeDepartmentStatusUseCase changeDepartmentStatusUseCase,
                                DeleteDepartmentUseCase deleteDepartmentUseCase,
                                GetDepartmentByIdUseCase getDepartmentByIdUseCase,
                                ListDepartmentsUseCase listDepartmentsUseCase) {
        this.createDepartmentUseCase = createDepartmentUseCase;
        this.updateDepartmentUseCase = updateDepartmentUseCase;
        this.changeDepartmentStatusUseCase = changeDepartmentStatusUseCase;
        this.deleteDepartmentUseCase = deleteDepartmentUseCase;
        this.getDepartmentByIdUseCase = getDepartmentByIdUseCase;
        this.listDepartmentsUseCase = listDepartmentsUseCase;
    }

    @GetMapping
    @Operation(summary = "List departments (paginated)")
    public ResponseEntity<PageResult<DepartmentResponse>> list(
            @RequestParam(required = false) UUID institutionId,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listDepartmentsUseCase.execute(institutionId, activeOnly, PageQuery.of(page, size))
                .map(DepartmentResponse::fromView));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get department by ID")
    public ResponseEntity<DepartmentResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(DepartmentResponse.fromView(getDepartmentByIdUseCase.execute(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a department")
    public ResponseEntity<DepartmentResponse> create(@Valid @RequestBody DepartmentRequest request) {
        var created = createDepartmentUseCase.execute(new CreateDepartmentCommand(
                request.institutionId(), request.name(), request.code(), request.responsible()));
        return ResponseEntity.status(HttpStatus.CREATED).body(DepartmentResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a department")
    public ResponseEntity<DepartmentResponse> update(@PathVariable UUID id,
                                                     @Valid @RequestBody DepartmentRequest request) {
        var updated = updateDepartmentUseCase.execute(new UpdateDepartmentCommand(
                id, request.institutionId(), request.name(), request.code(), request.responsible()));
        return ResponseEntity.ok(DepartmentResponse.fromDomain(updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate or deactivate a department")
    public ResponseEntity<DepartmentResponse> updateStatus(@PathVariable UUID id,
                                                           @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(DepartmentResponse.fromDomain(changeDepartmentStatusUseCase.execute(id, request.active())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a department")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteDepartmentUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
