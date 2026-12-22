package com.uce.brainForge.backEnd.monitoring.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "system_logs", schema = "brainforge")
@Getter
@Setter
@NoArgsConstructor
public class SystemLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "level", nullable = false, length = 20)
    private String level = "INFO";

    @Column(name = "category", nullable = false, length = 60)
    private String category = "system";

    @Column(name = "action", nullable = false, length = 120)
    private String action;

    @Column(name = "actor_user_id", nullable = true)
    private UUID actorUserId;

    @Column(name = "resource_type", nullable = true, length = 80)
    private String resourceType;

    @Column(name = "resource_id", nullable = true, length = 120)
    private String resourceId;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "details", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> details = new LinkedHashMap<>();

    @Column(name = "ip_address", nullable = true, length = 64)
    private String ipAddress;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = OffsetDateTime.now(ZoneOffset.UTC);
        }
        if (this.details == null) {
            this.details = new LinkedHashMap<>();
        }
        if (this.level == null) {
            this.level = "INFO";
        }
        if (this.category == null) {
            this.category = "system";
        }
    }
}
