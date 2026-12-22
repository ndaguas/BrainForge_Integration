package com.uce.brainForge.backEnd.aimodels.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;
import com.uce.brainForge.backEnd.common.shared.CollectionUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

@Getter
@Builder(toBuilder = true)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class AiModel {

    private final UUID id;
    private final String name;
    private final AiModelType modelType;
    private final String version;
    private final String framework;
    private final String description;
    private final String artifactUri;
    private final String artifactHash;
    private final Map<String, Object> configuration;
    private final Map<String, Object> metrics;
    private final boolean active;
    private final UUID createdByUserId;
    private final OffsetDateTime createdAt;
    private final OffsetDateTime updatedAt;

    public static AiModel createNew(String name,
                                    AiModelType modelType,
                                    String version,
                                    String framework,
                                    String description,
                                    String artifactUri,
                                    String artifactHash,
                                    Map<String, Object> configuration,
                                    Map<String, Object> metrics,
                                    UUID createdByUserId) {
        if (modelType == null) {
            throw new BusinessRuleException("INVALID_AI_MODEL_TYPE", "modelType is required");
        }
        if (createdByUserId == null) {
            throw new BusinessRuleException("INVALID_AI_MODEL", "createdByUserId is required");
        }
        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        return AiModel.builder()
                .id(null)
                .name(validateRequired(name, "AI_MODEL_NAME", 150))
                .modelType(modelType)
                .version(validateRequired(version, "AI_MODEL_VERSION", 50))
                .framework(normalizeOptional(framework, "AI_MODEL_FRAMEWORK", 80))
                .description(description)
                .artifactUri(artifactUri)
                .artifactHash(normalizeOptional(artifactHash, "AI_MODEL_ARTIFACT_HASH", 128))
                .configuration(CollectionUtils.mutableMap(configuration))
                .metrics(CollectionUtils.mutableMap(metrics))
                .active(false)
                .createdByUserId(createdByUserId)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public AiModel updateDetails(String name,
                                 AiModelType modelType,
                                 String version,
                                 String framework,
                                 String description,
                                 String artifactUri,
                                 String artifactHash,
                                 Map<String, Object> configuration,
                                 Map<String, Object> metrics) {
        if (modelType == null) {
            throw new BusinessRuleException("INVALID_AI_MODEL_TYPE", "modelType is required");
        }
        return this.toBuilder()
                .name(validateRequired(name, "AI_MODEL_NAME", 150))
                .modelType(modelType)
                .version(validateRequired(version, "AI_MODEL_VERSION", 50))
                .framework(normalizeOptional(framework, "AI_MODEL_FRAMEWORK", 80))
                .description(description)
                .artifactUri(artifactUri)
                .artifactHash(normalizeOptional(artifactHash, "AI_MODEL_ARTIFACT_HASH", 128))
                .configuration(configuration != null ? CollectionUtils.mutableMap(configuration) : CollectionUtils.mutableMap(this.configuration))
                .metrics(metrics != null ? CollectionUtils.mutableMap(metrics) : CollectionUtils.mutableMap(this.metrics))
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public AiModel changeStatus(boolean active) {
        return this.toBuilder()
                .active(active)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public AiModel updateMetrics(Map<String, Object> newMetrics) {
        Map<String, Object> merged = CollectionUtils.mutableMap(this.metrics);
        if (newMetrics != null) {
            merged.putAll(newMetrics);
        }
        return this.toBuilder()
                .metrics(merged)
                .updatedAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }

    public Map<String, Object> getConfiguration() {
        return CollectionUtils.unmodifiableMap(configuration);
    }

    public Map<String, Object> getMetrics() {
        return CollectionUtils.unmodifiableMap(metrics);
    }

    private static String validateRequired(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleException("INVALID_" + field, field + " must not be blank");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessRuleException("INVALID_" + field, field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }

    private static String normalizeOptional(String value, String field, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new BusinessRuleException("INVALID_" + field, field + " must not exceed " + maxLength + " characters");
        }
        return trimmed;
    }
}
