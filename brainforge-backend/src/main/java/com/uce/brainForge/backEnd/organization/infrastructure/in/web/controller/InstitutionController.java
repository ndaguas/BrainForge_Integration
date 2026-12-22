package com.uce.brainForge.backEnd.organization.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.command.dto.CreateInstitutionCommand;
import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateInstitutionCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeInstitutionStatusUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateInstitutionUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetInstitutionByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListInstitutionsUseCase;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request.InstitutionRequest;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request.StatusUpdateRequest;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.response.InstitutionResponse;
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
@RequestMapping("/api/institutions")
@Tag(name = "Institutions", description = "Institution catalog management")
public class InstitutionController {

    private final CreateInstitutionUseCase createInstitutionUseCase;
    private final UpdateInstitutionUseCase updateInstitutionUseCase;
    private final ChangeInstitutionStatusUseCase changeInstitutionStatusUseCase;
    private final DeleteInstitutionUseCase deleteInstitutionUseCase;
    private final GetInstitutionByIdUseCase getInstitutionByIdUseCase;
    private final ListInstitutionsUseCase listInstitutionsUseCase;

    public InstitutionController(CreateInstitutionUseCase createInstitutionUseCase,
                                 UpdateInstitutionUseCase updateInstitutionUseCase,
                                 ChangeInstitutionStatusUseCase changeInstitutionStatusUseCase,
                                 DeleteInstitutionUseCase deleteInstitutionUseCase,
                                 GetInstitutionByIdUseCase getInstitutionByIdUseCase,
                                 ListInstitutionsUseCase listInstitutionsUseCase) {
        this.createInstitutionUseCase = createInstitutionUseCase;
        this.updateInstitutionUseCase = updateInstitutionUseCase;
        this.changeInstitutionStatusUseCase = changeInstitutionStatusUseCase;
        this.deleteInstitutionUseCase = deleteInstitutionUseCase;
        this.getInstitutionByIdUseCase = getInstitutionByIdUseCase;
        this.listInstitutionsUseCase = listInstitutionsUseCase;
    }

    @GetMapping
    @Operation(summary = "List institutions (paginated)")
    public ResponseEntity<PageResult<InstitutionResponse>> list(
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listInstitutionsUseCase.execute(activeOnly, PageQuery.of(page, size))
                .map(InstitutionResponse::fromView));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get institution by ID")
    public ResponseEntity<InstitutionResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(InstitutionResponse.fromView(getInstitutionByIdUseCase.execute(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create an institution")
    public ResponseEntity<InstitutionResponse> create(@Valid @RequestBody InstitutionRequest request) {
        var created = createInstitutionUseCase.execute(new CreateInstitutionCommand(
                request.name(), request.code(), request.campus(), request.country(), request.city()));
        return ResponseEntity.status(HttpStatus.CREATED).body(InstitutionResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an institution")
    public ResponseEntity<InstitutionResponse> update(@PathVariable UUID id,
                                                      @Valid @RequestBody InstitutionRequest request) {
        var updated = updateInstitutionUseCase.execute(new UpdateInstitutionCommand(
                id, request.name(), request.code(), request.campus(), request.country(), request.city()));
        return ResponseEntity.ok(InstitutionResponse.fromDomain(updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate or deactivate an institution")
    public ResponseEntity<InstitutionResponse> updateStatus(@PathVariable UUID id,
                                                            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(InstitutionResponse.fromDomain(changeInstitutionStatusUseCase.execute(id, request.active())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an institution")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteInstitutionUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
