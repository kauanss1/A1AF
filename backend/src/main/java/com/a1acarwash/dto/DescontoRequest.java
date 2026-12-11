package com.a1acarwash.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record DescontoRequest(
        @NotNull @PositiveOrZero BigDecimal desconto
) {
}
