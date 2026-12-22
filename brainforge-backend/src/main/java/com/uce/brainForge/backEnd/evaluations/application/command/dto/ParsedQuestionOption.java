package com.uce.brainForge.backEnd.evaluations.application.command.dto;

public record ParsedQuestionOption(
        String optionKey,
        String optionText,
        boolean correct
) {
}
