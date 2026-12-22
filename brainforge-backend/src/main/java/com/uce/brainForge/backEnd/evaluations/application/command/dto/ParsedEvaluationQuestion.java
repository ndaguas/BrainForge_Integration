package com.uce.brainForge.backEnd.evaluations.application.command.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ParsedEvaluationQuestion(
        String questionKey,
        String prompt,
        BigDecimal points,
        List<ParsedQuestionOption> options,
        Map<String, Object> metadata
) {
}
