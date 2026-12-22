package com.uce.brainForge.backEnd.learning.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.learning.application.command.dto.CreatePracticeCommand;
import com.uce.brainForge.backEnd.learning.application.command.dto.UpdatePracticeCommand;
import com.uce.brainForge.backEnd.learning.application.command.port.in.CreatePracticeUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.DeletePracticeUseCase;
import com.uce.brainForge.backEnd.learning.application.command.port.in.UpdatePracticeUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.GetPracticeByIdUseCase;
import com.uce.brainForge.backEnd.learning.application.query.port.in.ListPracticesByModuleUseCase;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.CreatePracticeRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request.UpdatePracticeRequest;
import com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.response.PracticeResponse;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/practices")
@Tag(name = "Practices", description = "Interactive AI-assisted practices belonging to course modules")
public class PracticeController {

    private final CreatePracticeUseCase createPracticeUseCase;
    private final UpdatePracticeUseCase updatePracticeUseCase;
    private final DeletePracticeUseCase deletePracticeUseCase;
    private final ListPracticesByModuleUseCase listPracticesByModuleUseCase;
    private final GetPracticeByIdUseCase getPracticeByIdUseCase;
    private final SecurityUtils securityUtils;

    public PracticeController(CreatePracticeUseCase createPracticeUseCase,
                              UpdatePracticeUseCase updatePracticeUseCase,
                              DeletePracticeUseCase deletePracticeUseCase,
                              ListPracticesByModuleUseCase listPracticesByModuleUseCase,
                              GetPracticeByIdUseCase getPracticeByIdUseCase,
                              SecurityUtils securityUtils) {
        this.createPracticeUseCase = createPracticeUseCase;
        this.updatePracticeUseCase = updatePracticeUseCase;
        this.deletePracticeUseCase = deletePracticeUseCase;
        this.listPracticesByModuleUseCase = listPracticesByModuleUseCase;
        this.getPracticeByIdUseCase = getPracticeByIdUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping("/module/{moduleId}")
    @Operation(summary = "List practices of a course module ordered by orderIndex")
    public ResponseEntity<List<PracticeResponse>> listByModule(@PathVariable UUID moduleId,
                                                               Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(listPracticesByModuleUseCase.execute(moduleId, requester)
                .stream().map(PracticeResponse::fromView).toList());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a practice by ID")
    public ResponseEntity<PracticeResponse> getById(@PathVariable UUID id, Authentication authentication) {
        AuthenticatedUser requester = securityUtils.requireCurrentUser(authentication);
        return ResponseEntity.ok(PracticeResponse.fromView(getPracticeByIdUseCase.execute(id, requester)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Create a practice under a course module")
    public ResponseEntity<PracticeResponse> create(@Valid @RequestBody CreatePracticeRequest request) {
        var created = createPracticeUseCase.execute(new CreatePracticeCommand(
                request.moduleId(), request.title(), request.description(), request.practiceType(),
                request.aiModelId(), request.instructions(), request.content(), request.orderIndex()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(PracticeResponse.fromDomain(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Update a practice")
    public ResponseEntity<PracticeResponse> update(@PathVariable UUID id,
                                                   @Valid @RequestBody UpdatePracticeRequest request) {
        var updated = updatePracticeUseCase.execute(new UpdatePracticeCommand(
                id, request.title(), request.description(), request.practiceType(),
                request.aiModelId(), request.instructions(), request.content(),
                request.orderIndex(), request.active()
        ));
        return ResponseEntity.ok(PracticeResponse.fromDomain(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
    @Operation(summary = "Delete a practice")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deletePracticeUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }
}
