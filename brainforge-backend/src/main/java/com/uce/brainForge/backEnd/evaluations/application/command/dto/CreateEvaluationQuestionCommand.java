package com.uce.brainForge.backEnd.evaluations.application.command.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record CreateEvaluationQuestionCommand(
        UUID evaluationId,
        String questionKey,
        String prompt,
        BigDecimal points,
        Integer orderIndex,
        Map<String, Object> metadata,
        List<OptionInput> options
) {
    public record OptionInput(String optionKey, String optionText, boolean correct, Integer orderIndex) {
    }
}
