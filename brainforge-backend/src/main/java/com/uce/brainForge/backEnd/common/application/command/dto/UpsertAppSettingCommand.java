package com.uce.brainForge.backEnd.common.application.command.dto;

public record UpsertAppSettingCommand(
        String key,
        Object value,
        String valueType
) {
}
