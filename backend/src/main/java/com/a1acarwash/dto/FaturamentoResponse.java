package com.a1acarwash.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FaturamentoResponse(
        LocalDateTime inicio,
        LocalDateTime fim,
        BigDecimal faturamento,
        long ordensFinalizadas
) {
}
