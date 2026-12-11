package com.a1acarwash.dto;

import java.math.BigDecimal;

public record ServicoRealizadoResponse(
        Long tipoServicoId,
        String descricao,
        long quantidade,
        BigDecimal faturamento
) {
}
