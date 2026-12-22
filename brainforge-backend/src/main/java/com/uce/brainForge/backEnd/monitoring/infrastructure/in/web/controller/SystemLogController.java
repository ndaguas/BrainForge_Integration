package com.uce.brainForge.backEnd.monitoring.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.monitoring.application.query.dto.SystemLogView;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetLatestLogsUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetLogDetailUseCase;
import com.uce.brainForge.backEnd.monitoring.application.query.port.in.GetSystemLogsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin/logs")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "System Logs", description = "Audit and system log inspection for administrators")
public class SystemLogController {

    private final GetSystemLogsUseCase getSystemLogsUseCase;
    private final GetLatestLogsUseCase getLatestLogsUseCase;
    private final GetLogDetailUseCase getLogDetailUseCase;

    public SystemLogController(GetSystemLogsUseCase getSystemLogsUseCase,
                               GetLatestLogsUseCase getLatestLogsUseCase,
                               GetLogDetailUseCase getLogDetailUseCase) {
        this.getSystemLogsUseCase = getSystemLogsUseCase;
        this.getLatestLogsUseCase = getLatestLogsUseCase;
        this.getLogDetailUseCase = getLogDetailUseCase;
    }

    @GetMapping
    @Operation(summary = "Search and filter system logs (paginated)")
    public ResponseEntity<PageResult<SystemLogView>> list(
            @RequestParam(required = false) String level,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) UUID actorUserId,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime to,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(getSystemLogsUseCase.execute(
                level, category, actorUserId, q, from, to, PageQuery.of(page, size)));
    }

    @GetMapping("/latest")
    @Operation(summary = "Get the latest system logs for the admin header/feed")
    public ResponseEntity<List<SystemLogView>> latest(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(getLatestLogsUseCase.execute(limit));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get full detail of a system log entry")
    public ResponseEntity<SystemLogView> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(getLogDetailUseCase.execute(id));
    }
}
