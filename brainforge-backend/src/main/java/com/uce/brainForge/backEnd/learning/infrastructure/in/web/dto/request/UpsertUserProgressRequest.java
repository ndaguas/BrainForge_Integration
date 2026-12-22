package com.uce.brainForge.backEnd.learning.infrastructure.in.web.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpsertUserProgressRequest(
        @DecimalMin("0.00")
        @DecimalMax("100.00")
        BigDecimal progressPct,

        @Size(max = 20)
        String status
) {
}
