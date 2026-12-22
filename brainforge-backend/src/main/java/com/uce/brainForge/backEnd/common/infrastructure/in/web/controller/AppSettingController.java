package com.uce.brainForge.backEnd.common.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.application.command.dto.DeleteAppSettingCommand;
import com.uce.brainForge.backEnd.common.application.command.dto.UpsertAppSettingCommand;
import com.uce.brainForge.backEnd.common.application.command.port.in.DeleteAppSettingUseCase;
import com.uce.brainForge.backEnd.common.application.command.port.in.UpsertAppSettingUseCase;
import com.uce.brainForge.backEnd.common.application.query.port.in.GetAppSettingByKeyUseCase;
import com.uce.brainForge.backEnd.common.application.query.port.in.ListAppSettingsUseCase;
import com.uce.brainForge.backEnd.common.infrastructure.in.web.dto.request.UpsertAppSettingRequest;
import com.uce.brainForge.backEnd.common.infrastructure.in.web.dto.response.AppSettingResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/settings")
@Tag(name = "App Settings", description = "Global application settings management")
@PreAuthorize("hasRole('ADMIN')")
public class AppSettingController {

    private final UpsertAppSettingUseCase upsertAppSettingUseCase;
    private final DeleteAppSettingUseCase deleteAppSettingUseCase;
    private final GetAppSettingByKeyUseCase getAppSettingByKeyUseCase;
    private final ListAppSettingsUseCase listAppSettingsUseCase;

    public AppSettingController(UpsertAppSettingUseCase upsertAppSettingUseCase,
                                DeleteAppSettingUseCase deleteAppSettingUseCase,
                                GetAppSettingByKeyUseCase getAppSettingByKeyUseCase,
                                ListAppSettingsUseCase listAppSettingsUseCase) {
        this.upsertAppSettingUseCase = upsertAppSettingUseCase;
        this.deleteAppSettingUseCase = deleteAppSettingUseCase;
        this.getAppSettingByKeyUseCase = getAppSettingByKeyUseCase;
        this.listAppSettingsUseCase = listAppSettingsUseCase;
    }

    @GetMapping
    @Operation(summary = "List application settings")
    public ResponseEntity<List<AppSettingResponse>> list(@RequestParam(required = false) String valueType) {
        return ResponseEntity.ok(listAppSettingsUseCase.execute(valueType)
                .stream().map(AppSettingResponse::fromView).toList());
    }

    @GetMapping("/{key}")
    @Operation(summary = "Get application setting by key")
    public ResponseEntity<AppSettingResponse> getByKey(@PathVariable String key) {
        return ResponseEntity.ok(AppSettingResponse.fromView(getAppSettingByKeyUseCase.execute(key)));
    }

    @PutMapping("/{key}")
    @Operation(summary = "Create or update an application setting")
    public ResponseEntity<AppSettingResponse> upsert(@PathVariable String key,
                                                     @Valid @RequestBody UpsertAppSettingRequest request) {
        var saved = upsertAppSettingUseCase.execute(
                new UpsertAppSettingCommand(key, request.value(), request.valueType()));
        return ResponseEntity.ok(AppSettingResponse.fromDomain(saved));
    }

    @DeleteMapping("/{key}")
    @Operation(summary = "Delete an application setting")
    public ResponseEntity<Void> delete(@PathVariable String key) {
        deleteAppSettingUseCase.execute(new DeleteAppSettingCommand(key));
        return ResponseEntity.noContent().build();
    }
}
