package com.uce.brainForge.backEnd.aimodels.domain.model;

import com.uce.brainForge.backEnd.common.domain.exception.BusinessRuleException;

import java.util.Locale;

public enum AiModelType {
    VISION("vision"),
    CLASSIFICATION("classification"),
    DETECTION("detection"),
    TUTOR("tutor");

    private final String dbValue;

    AiModelType(String dbValue) {
        this.dbValue = dbValue;
    }

    public String toDbValue() {
        return dbValue;
    }

    public static AiModelType fromDbValue(String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new BusinessRuleException("INVALID_AI_MODEL_TYPE", "modelType must not be blank");
        }
        String normalized = rawValue.trim().toLowerCase(Locale.ROOT);
        for (AiModelType type : values()) {
            if (type.dbValue.equals(normalized)) {
                return type;
            }
        }
        throw new BusinessRuleException("INVALID_AI_MODEL_TYPE",
                "Unsupported modelType: " + rawValue + ". Allowed: vision, classification, detection, tutor");
    }
}
