package com.uce.brainForge.backEnd.common.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

@Getter
@Setter
@Entity
@Table(name = "app_settings", schema = "brainforge")
public class AppSettingEntity {

    @Id
    @Column(name = "key", nullable = false, length = 150)
    private String key;

    @JdbcTypeCode(SqlTypes.JSON)
    @ColumnDefault("'null'::jsonb")
    @Column(name = "value", nullable = false, columnDefinition = "jsonb")
    private Object value = Map.of();

    @ColumnDefault("'json'")
    @Column(name = "value_type", nullable = false, length = 30)
    private String valueType = "json";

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
        if (value == null) {
            value = Map.of();
        }
        if (valueType == null || valueType.isBlank()) {
            valueType = "json";
        }
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now(ZoneOffset.UTC);
    }
}
