package com.a1acarwash.dto;

import com.a1acarwash.domain.StatusOS;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record HistoricoResponse(
        Long ordemServicoId,
        LocalDateTime dataHora,
        StatusOS status,
        BigDecimal valorTotal,
        String cliente,
        String veiculo
) {
}
