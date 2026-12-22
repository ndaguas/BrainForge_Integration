package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.evaluations.application.command.port.in.AddEvaluationAllowedStudentsUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.RemoveEvaluationAllowedStudentUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationAllowedStudentView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationAllowedStudentsUseCase;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.AddAllowedStudentsRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/evaluations/{evaluationId}/allowed-students")
@PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
@Tag(name = "Evaluation Allowed Students", description = "Whitelist access control for restricted evaluations")
public class EvaluationAllowedStudentController {

    private final AddEvaluationAllowedStudentsUseCase addAllowedStudentsUseCase;
    private final RemoveEvaluationAllowedStudentUseCase removeAllowedStudentUseCase;
    private final ListEvaluationAllowedStudentsUseCase listAllowedStudentsUseCase;

    public EvaluationAllowedStudentController(AddEvaluationAllowedStudentsUseCase addAllowedStudentsUseCase,
                                              RemoveEvaluationAllowedStudentUseCase removeAllowedStudentUseCase,
                                              ListEvaluationAllowedStudentsUseCase listAllowedStudentsUseCase) {
        this.addAllowedStudentsUseCase = addAllowedStudentsUseCase;
        this.removeAllowedStudentUseCase = removeAllowedStudentUseCase;
        this.listAllowedStudentsUseCase = listAllowedStudentsUseCase;
    }

    @GetMapping
    @Operation(summary = "List allowed students for an evaluation")
    public ResponseEntity<List<EvaluationAllowedStudentView>> list(@PathVariable UUID evaluationId) {
        return ResponseEntity.ok(listAllowedStudentsUseCase.execute(evaluationId));
    }

    @PostMapping
    @Operation(summary = "Add one or more allowed students to an evaluation")
    public ResponseEntity<List<EvaluationAllowedStudentView>> add(@PathVariable UUID evaluationId,
                                                                  @Valid @RequestBody AddAllowedStudentsRequest request) {
        var added = addAllowedStudentsUseCase.execute(evaluationId, request.studentIds())
                .stream()
                .map(s -> new EvaluationAllowedStudentView(s.getEvaluationId(), s.getStudentId(), s.getJoinedAt()))
                .toList();
        return ResponseEntity.status(HttpStatus.CREATED).body(added);
    }

    @DeleteMapping("/{studentId}")
    @Operation(summary = "Remove a student from the evaluation allowed list")
    public ResponseEntity<Void> remove(@PathVariable UUID evaluationId, @PathVariable UUID studentId) {
        removeAllowedStudentUseCase.execute(evaluationId, studentId);
        return ResponseEntity.noContent().build();
    }
}
