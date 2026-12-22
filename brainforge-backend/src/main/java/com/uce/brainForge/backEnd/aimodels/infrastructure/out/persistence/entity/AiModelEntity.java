package com.uce.brainForge.backEnd.aimodels.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "ai_models", schema = "brainforge", uniqueConstraints = {
        @UniqueConstraint(name = "uq_ai_models_name_version", columnNames = {"name", "version"})
})
public class AiModelEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @ColumnDefault("gen_random_uuid()")
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "model_type", nullable = false, length = 50)
    private String modelType;

    @Column(name = "version", nullable = false, length = 50)
    private String version;

    @Column(name = "framework", length = 80)
    private String framework;

    @Column(name = "description", length = Integer.MAX_VALUE)
    private String description;

    @Column(name = "artifact_uri", length = Integer.MAX_VALUE)
    private String artifactUri;

    @Column(name = "artifact_hash", length = 128)
    private String artifactHash;

    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnDefault("'{}'::jsonb")
    @Column(name = "configuration", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> configuration = new LinkedHashMap<>();

    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnDefault("'{}'::jsonb")
    @Column(name = "metrics", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> metrics = new LinkedHashMap<>();

    @ColumnDefault("false")
    @Column(name = "is_active", nullable = false)
    private boolean isActive = false;

    @Column(name = "created_by", nullable = false)
    private UUID createdBy;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
        if (configuration == null) {
            configuration = new LinkedHashMap<>();
        }
        if (metrics == null) {
            metrics = new LinkedHashMap<>();
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
