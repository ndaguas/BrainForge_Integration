package com.uce.brainForge.backEnd.notifications.infrastructure.in.web.controller;

import com.uce.brainForge.backEnd.common.infrastructure.security.SecurityUtils;
import com.uce.brainForge.backEnd.common.shared.AuthenticatedUser;
import com.uce.brainForge.backEnd.common.shared.PageQuery;
import com.uce.brainForge.backEnd.common.shared.PageResult;
import com.uce.brainForge.backEnd.notifications.application.command.dto.SendNotificationCommand;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.ConfigureNotificationSettingsUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.DeleteNotificationUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.MarkAllNotificationsAsReadUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.MarkNotificationAsReadUseCase;
import com.uce.brainForge.backEnd.notifications.application.command.port.in.SendNotificationUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.CountUnreadNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.GetLatestNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.GetNotificationSettingsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ListUserNotificationsByTypeUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ListUserNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.application.query.port.in.ReviewNotificationsUseCase;
import com.uce.brainForge.backEnd.notifications.infrastructure.in.web.dto.request.SendNotificationRequest;
import com.uce.brainForge.backEnd.notifications.infrastructure.in.web.dto.response.NotificationCountResponse;
import com.uce.brainForge.backEnd.notifications.infrastructure.in.web.dto.response.NotificationResponse;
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

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications", description = "In-app user notifications, filtering by type, and admin configuration")
public class NotificationController {

    private final SendNotificationUseCase sendNotificationUseCase;
    private final MarkNotificationAsReadUseCase markNotificationAsReadUseCase;
    private final MarkAllNotificationsAsReadUseCase markAllNotificationsAsReadUseCase;
    private final DeleteNotificationUseCase deleteNotificationUseCase;
    private final ConfigureNotificationSettingsUseCase configureNotificationSettingsUseCase;
    private final ListUserNotificationsUseCase listUserNotificationsUseCase;
    private final ListUserNotificationsByTypeUseCase listUserNotificationsByTypeUseCase;
    private final GetLatestNotificationsUseCase getLatestNotificationsUseCase;
    private final ReviewNotificationsUseCase reviewNotificationsUseCase;
    private final GetNotificationSettingsUseCase getNotificationSettingsUseCase;
    private final CountUnreadNotificationsUseCase countUnreadNotificationsUseCase;
    private final SecurityUtils securityUtils;

    public NotificationController(SendNotificationUseCase sendNotificationUseCase,
                                  MarkNotificationAsReadUseCase markNotificationAsReadUseCase,
                                  MarkAllNotificationsAsReadUseCase markAllNotificationsAsReadUseCase,
                                  DeleteNotificationUseCase deleteNotificationUseCase,
                                  ConfigureNotificationSettingsUseCase configureNotificationSettingsUseCase,
                                  ListUserNotificationsUseCase listUserNotificationsUseCase,
                                  ListUserNotificationsByTypeUseCase listUserNotificationsByTypeUseCase,
                                  GetLatestNotificationsUseCase getLatestNotificationsUseCase,
                                  ReviewNotificationsUseCase reviewNotificationsUseCase,
                                  GetNotificationSettingsUseCase getNotificationSettingsUseCase,
                                  CountUnreadNotificationsUseCase countUnreadNotificationsUseCase,
                                  SecurityUtils securityUtils) {
        this.sendNotificationUseCase = sendNotificationUseCase;
        this.markNotificationAsReadUseCase = markNotificationAsReadUseCase;
        this.markAllNotificationsAsReadUseCase = markAllNotificationsAsReadUseCase;
        this.deleteNotificationUseCase = deleteNotificationUseCase;
        this.configureNotificationSettingsUseCase = configureNotificationSettingsUseCase;
        this.listUserNotificationsUseCase = listUserNotificationsUseCase;
        this.listUserNotificationsByTypeUseCase = listUserNotificationsByTypeUseCase;
        this.getLatestNotificationsUseCase = getLatestNotificationsUseCase;
        this.reviewNotificationsUseCase = reviewNotificationsUseCase;
        this.getNotificationSettingsUseCase = getNotificationSettingsUseCase;
        this.countUnreadNotificationsUseCase = countUnreadNotificationsUseCase;
        this.securityUtils = securityUtils;
    }

    @GetMapping
    @Operation(summary = "List authenticated user's notifications (optional filter by type)")
    public ResponseEntity<PageResult<NotificationResponse>> listMyNotifications(
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        var result = (type != null && !type.isBlank())
                ? listUserNotificationsByTypeUseCase.execute(userId, type, unreadOnly, PageQuery.of(page, size))
                : listUserNotificationsUseCase.execute(userId, unreadOnly, PageQuery.of(page, size));
        return ResponseEntity.ok(result.map(NotificationResponse::fromView));
    }

    @GetMapping("/latest")
    @Operation(summary = "Get latest notifications for the authenticated user")
    public ResponseEntity<List<NotificationResponse>> getLatest(
            @RequestParam(defaultValue = "10") int limit,
            Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(getLatestNotificationsUseCase.execute(userId, limit)
                .stream().map(NotificationResponse::fromView).toList());
    }

    @GetMapping("/activities")
    @Operation(summary = "List authenticated user's activity notifications")
    public ResponseEntity<PageResult<NotificationResponse>> listActivityNotifications(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listUserNotificationsByTypeUseCase
                .execute(userId, "activity", unreadOnly, PageQuery.of(page, size))
                .map(NotificationResponse::fromView));
    }

    @GetMapping("/evaluations")
    @Operation(summary = "List authenticated user's evaluation notifications")
    public ResponseEntity<PageResult<NotificationResponse>> listEvaluationNotifications(
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(listUserNotificationsByTypeUseCase
                .execute(userId, "evaluation", unreadOnly, PageQuery.of(page, size))
                .map(NotificationResponse::fromView));
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Count authenticated user's unread notifications")
    public ResponseEntity<NotificationCountResponse> countUnread(Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(new NotificationCountResponse(countUnreadNotificationsUseCase.execute(userId)));
    }

    @GetMapping("/admin/review")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Review all notifications across users (admin only)")
    public ResponseEntity<PageResult<NotificationResponse>> reviewAll(
            @RequestParam(required = false) UUID userId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean isRead,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(reviewNotificationsUseCase.execute(userId, type, isRead, PageQuery.of(page, size))
                .map(NotificationResponse::fromView));
    }

    @GetMapping("/admin/config")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get global notification configuration (admin only)")
    public ResponseEntity<Map<String, Object>> getConfig() {
        return ResponseEntity.ok(getNotificationSettingsUseCase.execute());
    }

    @PutMapping("/admin/config")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Configure global notification settings (admin only)")
    public ResponseEntity<Map<String, Object>> updateConfig(@RequestBody Map<String, Object> config) {
        return ResponseEntity.ok(configureNotificationSettingsUseCase.execute(config));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PROFESSOR')")
    @Operation(summary = "Send an in-app notification to a user")
    public ResponseEntity<NotificationResponse> send(@Valid @RequestBody SendNotificationRequest request) {
        var created = sendNotificationUseCase.execute(new SendNotificationCommand(
                request.userId(), request.title(), request.message(),
                request.type(), request.metadata(), request.sourceKey()));
        return ResponseEntity.status(HttpStatus.CREATED).body(NotificationResponse.fromDomain(created));
    }

    @PatchMapping("/{id}/read")
    @Operation(summary = "Mark a notification as read")
    public ResponseEntity<NotificationResponse> markAsRead(@PathVariable UUID id, Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(NotificationResponse.fromDomain(markNotificationAsReadUseCase.execute(id, userId)));
    }

    @PatchMapping("/read-all")
    @Operation(summary = "Mark all authenticated user's notifications as read")
    public ResponseEntity<NotificationCountResponse> markAllAsRead(Authentication authentication) {
        UUID userId = securityUtils.requireUserId(authentication);
        return ResponseEntity.ok(new NotificationCountResponse(markAllNotificationsAsReadUseCase.execute(userId)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a notification")
    public ResponseEntity<Void> delete(@PathVariable UUID id, Authentication authentication) {
        AuthenticatedUser current = securityUtils.requireCurrentUser(authentication);
        deleteNotificationUseCase.execute(id, current.userId(), current.role());
        return ResponseEntity.noContent().build();
    }
}
