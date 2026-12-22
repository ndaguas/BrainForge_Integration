package com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.aimodels.application.command.dto.CreateAiModelCommand;
import com.uce.brainForge.backEnd.aimodels.application.command.dto.UpdateAiModelCommand;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.ChangeAiModelStatusUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.CreateAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.DeleteAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.UpdateAiModelMetricsUseCase;
import com.uce.brainForge.backEnd.aimodels.application.command.port.in.UpdateAiModelUseCase;
import com.uce.brainForge.backEnd.aimodels.application.query.port.in.GetAiModelByIdUseCase;
import com.uce.brainForge.backEnd.aimodels.application.query.port.in.ListAiModelsUseCase;
import com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.dto.request.AiModelMetricsRequest;
import com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.dto.request.AiModelRequest;
import com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.dto.request.AiModelStatusRequest;
import com.uce.brainForge.backEnd.aimodels.infrastructure.in.web.dto.response.AiModelResponse;
import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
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
@RequestMapping("/api/ai-models")
@Tag(name = "AI Models", description = "AI model registry management")
public class AiModelController {

    private final CreateAiModelUseCase createAiModelUseCase;
    private final UpdateAiModelUseCase updateAiModelUseCase;
    private final ChangeAiModelStatusUseCase changeAiModelStatusUseCase;
    private final UpdateAiModelMetricsUseCase updateAiModelMetricsUseCase;
    private final DeleteAiModelUseCase deleteAiModelUseCase;
    private final GetAiModelByIdUseCase getAiModelByIdUseCase;
    private final ListAiModelsUseCase listAiModelsUseCase;
    private final SecurityUtils securityUtils;

    public AiModelController(CreateAiModelUseCase createAiModelUseCase,
                             UpdateAiModelUseCase updateAiModelUseCase,
                             ChangeAiModelStatusUseCase changeAiModelStatusUseCase,
                             UpdateAiModelMetricsUseCase updateAiModelMetricsUseCase,
                             DeleteAiModelUseCase deleteAiModelUseCase,
                             GetAiModelByIdUseCase getAiModelByIdUseCase,
                             ListAiModelsUseCase listAiModelsUseCase,
                             SecurityUtils securityUtils) {
        this.createAiModelUseCase = createAiModelUseCase;
        this.updateAiModelUseCase = updateAiModelUseCase;
        this.changeAiModelStatusUseCase = changeAiModelStatusUseCase;
        this.updateAiModelMetricsUseCase = updateAiModelMetricsUseCase;
        this.deleteAiModelUseCase = deleteAiModelUseCase;
        this.getAiModelByIdUseCase = getAiModelByIdUseCase;
        this.listAiModelsUseCase = listAiModelsUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @Operation(summary = "List AI models (paginated)")
    public ResponseEntity<PageResult<AiModelResponse>> list(
            @RequestParam(required = false) String modelType,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        var result = listAiModelsUseCase.execute(modelType, activeOnly, PageQuery.of(page, size))
                .map(AiModelResponse::fromView);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get AI model by ID")
    public ResponseEntity<AiModelResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(AiModelResponse.fromView(getAiModelByIdUseCase.execute(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "Register a new AI model")
    public ResponseEntity<AiModelResponse> create(@Valid @RequestBody AiModelRequest request,
                                                  Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        var created = createAiModelUseCase.execute(new CreateAiModelCommand(
                request.name(), request.modelType(), request.version(), request.framework(),
                request.description(), request.artifactUri(), request.artifactHash(),
                request.configuration(), request.metrics(), userId));
        return ResponseEntity.status(HttpStatus.CREATED).body(AiModelResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "Update an AI model")
    public ResponseEntity<AiModelResponse> update(@PathVariable UUID id,
                                                  @Valid @RequestBody AiModelRequest request) {
        var updated = updateAiModelUseCase.execute(new UpdateAiModelCommand(
                id, request.name(), request.modelType(), request.version(), request.framework(),
                request.description(), request.artifactUri(), request.artifactHash(),
                request.configuration(), request.metrics()));
        return ResponseEntity.ok(AiModelResponse.fromDomain(updated));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activate or deactivate an AI model")
    public ResponseEntity<AiModelResponse> updateStatus(@PathVariable UUID id,
                                                        @Valid @RequestBody AiModelStatusRequest request) {
        return ResponseEntity.ok(AiModelResponse.fromDomain(changeAiModelStatusUseCase.execute(id, request.active())));
    }

    @PatchMapping("/{id}/metrics")
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "Update AI model metrics")
    public ResponseEntity<AiModelResponse> updateMetrics(@PathVariable UUID id,
                                                         @Valid @RequestBody AiModelMetricsRequest request) {
        return ResponseEntity.ok(AiModelResponse.fromDomain(updateAiModelMetricsUseCase.execute(id, request.metrics())));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an AI model")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteAiModelUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
