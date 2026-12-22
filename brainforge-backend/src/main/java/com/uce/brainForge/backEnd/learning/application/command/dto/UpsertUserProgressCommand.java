package com.uce.brainForge.backEnd.learning.application.command.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record UpsertUserProgressCommand(
        UUID studentId,
        UUID activityId,
        BigDecimal progressPct,
        String status
) {
}
