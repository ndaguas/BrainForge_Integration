package com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.evaluations.application.command.dto.CreateEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.dto.UpdateEvaluationQuestionCommand;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.AddEvaluationQuestionOptionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.CreateEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationQuestionOptionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.DeleteEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationQuestionOptionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.command.port.in.UpdateEvaluationQuestionUseCase;
import com.uce.brainForge.backEnd.evaluations.application.query.dto.EvaluationQuestionView;
import com.uce.brainForge.backEnd.evaluations.application.query.port.in.ListEvaluationQuestionsUseCase;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.EvaluationQuestionOptionRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.request.EvaluationQuestionRequest;
import com.uce.brainForge.backEnd.evaluations.infrastructure.in.web.dto.response.EvaluationQuestionResponse;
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
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/evaluations/{evaluationId}/questions")
@PreAuthorize("hasAnyRole('PROFESSOR', 'ADMIN')")
@Tag(name = "Evaluation Questions", description = "Normalized evaluation questions and options management")
public class EvaluationQuestionController {

    private final CreateEvaluationQuestionUseCase createQuestionUseCase;
    private final UpdateEvaluationQuestionUseCase updateQuestionUseCase;
    private final DeleteEvaluationQuestionUseCase deleteQuestionUseCase;
    private final AddEvaluationQuestionOptionUseCase addOptionUseCase;
    private final UpdateEvaluationQuestionOptionUseCase updateOptionUseCase;
    private final DeleteEvaluationQuestionOptionUseCase deleteOptionUseCase;
    private final ListEvaluationQuestionsUseCase listEvaluationQuestionsUseCase;

    public EvaluationQuestionController(CreateEvaluationQuestionUseCase createQuestionUseCase,
                                        UpdateEvaluationQuestionUseCase updateQuestionUseCase,
                                        DeleteEvaluationQuestionUseCase deleteQuestionUseCase,
                                        AddEvaluationQuestionOptionUseCase addOptionUseCase,
                                        UpdateEvaluationQuestionOptionUseCase updateOptionUseCase,
                                        DeleteEvaluationQuestionOptionUseCase deleteOptionUseCase,
                                        ListEvaluationQuestionsUseCase listEvaluationQuestionsUseCase) {
        this.createQuestionUseCase = createQuestionUseCase;
        this.updateQuestionUseCase = updateQuestionUseCase;
        this.deleteQuestionUseCase = deleteQuestionUseCase;
        this.addOptionUseCase = addOptionUseCase;
        this.updateOptionUseCase = updateOptionUseCase;
        this.deleteOptionUseCase = deleteOptionUseCase;
        this.listEvaluationQuestionsUseCase = listEvaluationQuestionsUseCase;
    }

    @GetMapping
    @Operation(summary = "List normalized questions and options of an evaluation")
    public ResponseEntity<List<EvaluationQuestionView>> list(@PathVariable UUID evaluationId,
                                                             @RequestParam(required = false) Integer revision) {
        return ResponseEntity.ok(listEvaluationQuestionsUseCase.execute(evaluationId, revision));
    }

    @PostMapping
    @Operation(summary = "Create a normalized question (with optional options)")
    public ResponseEntity<EvaluationQuestionResponse> createQuestion(
            @PathVariable UUID evaluationId,
            @Valid @RequestBody EvaluationQuestionRequest request) {
        List<CreateEvaluationQuestionCommand.OptionInput> options = request.options() == null
                ? List.of()
                : request.options().stream()
                .map(o -> new CreateEvaluationQuestionCommand.OptionInput(
                        o.optionKey(), o.optionText(), Boolean.TRUE.equals(o.correct()), o.orderIndex()))
                .toList();
        var created = createQuestionUseCase.execute(new CreateEvaluationQuestionCommand(
                evaluationId, request.questionKey(), request.prompt(), request.points(),
                request.orderIndex(), request.metadata(), options
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(EvaluationQuestionResponse.fromDomain(created));
    }

    @PutMapping("/{questionId}")
    @Operation(summary = "Update a normalized question")
    public ResponseEntity<EvaluationQuestionResponse> updateQuestion(
            @PathVariable UUID evaluationId,
            @PathVariable UUID questionId,
            @Valid @RequestBody EvaluationQuestionRequest request) {
        var updated = updateQuestionUseCase.execute(new UpdateEvaluationQuestionCommand(
                evaluationId, questionId, request.questionKey(), request.prompt(),
                request.points(), request.orderIndex(), request.metadata()
        ));
        return ResponseEntity.ok(EvaluationQuestionResponse.fromDomain(updated));
    }

    @DeleteMapping("/{questionId}")
    @Operation(summary = "Delete a normalized question")
    public ResponseEntity<Void> deleteQuestion(@PathVariable UUID evaluationId, @PathVariable UUID questionId) {
        deleteQuestionUseCase.execute(evaluationId, questionId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{questionId}/options")
    @Operation(summary = "Add an option to a question")
    public ResponseEntity<EvaluationQuestionResponse.OptionResponse> addOption(
            @PathVariable UUID evaluationId,
            @PathVariable UUID questionId,
            @Valid @RequestBody EvaluationQuestionOptionRequest request) {
        var created = addOptionUseCase.execute(
                evaluationId, questionId, request.optionKey(), request.optionText(),
                Boolean.TRUE.equals(request.correct()), request.orderIndex());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(EvaluationQuestionResponse.OptionResponse.fromDomain(created));
    }

    @PutMapping("/{questionId}/options/{optionId}")
    @Operation(summary = "Update a question option")
    public ResponseEntity<EvaluationQuestionResponse.OptionResponse> updateOption(
            @PathVariable UUID evaluationId,
            @PathVariable UUID questionId,
            @PathVariable UUID optionId,
            @Valid @RequestBody EvaluationQuestionOptionRequest request) {
        var updated = updateOptionUseCase.execute(
                evaluationId, questionId, optionId, request.optionKey(), request.optionText(),
                request.correct(), request.orderIndex());
        return ResponseEntity.ok(EvaluationQuestionResponse.OptionResponse.fromDomain(updated));
    }

    @DeleteMapping("/{questionId}/options/{optionId}")
    @Operation(summary = "Delete a question option")
    public ResponseEntity<Void> deleteOption(@PathVariable UUID evaluationId,
                                             @PathVariable UUID questionId,
                                             @PathVariable UUID optionId) {
        deleteOptionUseCase.execute(evaluationId, questionId, optionId);
        return ResponseEntity.noContent().build();
    }
}
