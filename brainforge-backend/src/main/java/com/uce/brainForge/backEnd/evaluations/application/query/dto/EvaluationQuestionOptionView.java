package com.uce.brainForge.backEnd.evaluations.application.query.dto;

import java.util.UUID;

public record EvaluationQuestionOptionView(
        UUID id,
        UUID questionId,
        String optionKey,
        String optionText,
        boolean correct,
        int orderIndex
) {
}
