package com.a1acarwash.dto;

import java.math.BigDecimal;

public record DesempenhoLavadorResponse(
        Long lavadorId,
        String nome,
        long ordensFinalizadas,
        BigDecimal faturamentoGerado
) {
}
