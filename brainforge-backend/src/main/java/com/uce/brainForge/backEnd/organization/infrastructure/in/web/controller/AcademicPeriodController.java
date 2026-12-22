package com.uce.brainForge.backEnd.organization.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.organization.application.command.dto.CreateAcademicPeriodCommand;
import com.uce.brainForge.backEnd.organization.application.command.dto.UpdateAcademicPeriodCommand;
import com.uce.brainForge.backEnd.organization.application.command.port.in.ChangeAcademicPeriodFlagsUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.CreateAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.DeleteAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.application.command.port.in.UpdateAcademicPeriodUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.GetAcademicPeriodByIdUseCase;
import com.uce.brainForge.backEnd.organization.application.query.port.in.ListAcademicPeriodsUseCase;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request.AcademicPeriodFlagsRequest;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.request.AcademicPeriodRequest;
import com.uce.brainForge.backEnd.organization.infrastructure.in.web.dto.response.AcademicPeriodResponse;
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
@RequestMapping("/api/academic-periods")
@Tag(name = "Academic Periods", description = "Academic periods management")
public class AcademicPeriodController {

    private final CreateAcademicPeriodUseCase createAcademicPeriodUseCase;
    private final UpdateAcademicPeriodUseCase updateAcademicPeriodUseCase;
    private final ChangeAcademicPeriodFlagsUseCase changeAcademicPeriodFlagsUseCase;
    private final DeleteAcademicPeriodUseCase deleteAcademicPeriodUseCase;
    private final GetAcademicPeriodByIdUseCase getAcademicPeriodByIdUseCase;
    private final ListAcademicPeriodsUseCase listAcademicPeriodsUseCase;

    public AcademicPeriodController(CreateAcademicPeriodUseCase createAcademicPeriodUseCase,
                                    UpdateAcademicPeriodUseCase updateAcademicPeriodUseCase,
                                    ChangeAcademicPeriodFlagsUseCase changeAcademicPeriodFlagsUseCase,
                                    DeleteAcademicPeriodUseCase deleteAcademicPeriodUseCase,
                                    GetAcademicPeriodByIdUseCase getAcademicPeriodByIdUseCase,
                                    ListAcademicPeriodsUseCase listAcademicPeriodsUseCase) {
        this.createAcademicPeriodUseCase = createAcademicPeriodUseCase;
        this.updateAcademicPeriodUseCase = updateAcademicPeriodUseCase;
        this.changeAcademicPeriodFlagsUseCase = changeAcademicPeriodFlagsUseCase;
        this.deleteAcademicPeriodUseCase = deleteAcademicPeriodUseCase;
        this.getAcademicPeriodByIdUseCase = getAcademicPeriodByIdUseCase;
        this.listAcademicPeriodsUseCase = listAcademicPeriodsUseCase;
    }

    @GetMapping
    @Operation(summary = "List academic periods (paginated)")
    public ResponseEntity<PageResult<AcademicPeriodResponse>> list(
            @RequestParam(required = false) UUID institutionId,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(required = false) Boolean visibleOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(listAcademicPeriodsUseCase.execute(
                institutionId, activeOnly, visibleOnly, PageQuery.of(page, size))
                .map(AcademicPeriodResponse::fromView));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get academic period by ID")
    public ResponseEntity<AcademicPeriodResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(AcademicPeriodResponse.fromView(getAcademicPeriodByIdUseCase.execute(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create an academic period")
    public ResponseEntity<AcademicPeriodResponse> create(@Valid @RequestBody AcademicPeriodRequest request) {
        var created = createAcademicPeriodUseCase.execute(new CreateAcademicPeriodCommand(
                request.institutionId(), request.code(), request.name(),
                request.startDate(), request.endDate(), request.visible()));
        return ResponseEntity.status(HttpStatus.CREATED).body(AcademicPeriodResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an academic period")
    public ResponseEntity<AcademicPeriodResponse> update(@PathVariable UUID id,
                                                         @Valid @RequestBody AcademicPeriodRequest request) {
        var updated = updateAcademicPeriodUseCase.execute(new UpdateAcademicPeriodCommand(
                id, request.institutionId(), request.code(), request.name(),
                request.startDate(), request.endDate(), request.visible(), request.active()));
        return ResponseEntity.ok(AcademicPeriodResponse.fromDomain(updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Toggle academic period visibility or active status")
    public ResponseEntity<AcademicPeriodResponse> updateFlags(@PathVariable UUID id,
                                                              @Valid @RequestBody AcademicPeriodFlagsRequest request) {
        return ResponseEntity.ok(AcademicPeriodResponse.fromDomain(
                changeAcademicPeriodFlagsUseCase.execute(id, request.visible(), request.active())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an academic period")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteAcademicPeriodUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
